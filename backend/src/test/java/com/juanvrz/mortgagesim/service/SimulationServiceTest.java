package com.juanvrz.mortgagesim.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import com.juanvrz.mortgagesim.model.PlanId;
import com.juanvrz.mortgagesim.model.PlanResult;
import com.juanvrz.mortgagesim.model.SimulationRequest;
import com.juanvrz.mortgagesim.model.SimulationResult;
import com.juanvrz.mortgagesim.model.YearlySnapshot;
import com.juanvrz.mortgagesim.service.InsufficientFundsException.Reason;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SimulationServiceTest {

    private final SimulationService service = new SimulationService();

    /** 100,000 house, 10% costs, 20% down payment, no growth, no inflation, 30 years. */
    private static SimulationRequest request(double savings, double budget, double mortgageRate,
                                             int mortgageYears, double investmentReturn, double buffer) {
        return request(savings, budget, mortgageRate, mortgageYears, investmentReturn, buffer, 0);
    }

    private static SimulationRequest request(double savings, double budget, double mortgageRate, int mortgageYears,
                                             double investmentReturn, double buffer, double appreciation) {
        return new SimulationRequest(eur(100_000), eur(0.10), eur(savings), eur(budget), eur(0.20),
                eur(mortgageRate), mortgageYears, eur(investmentReturn), eur(appreciation), eur(0), eur(buffer), 30);
    }

    private static BigDecimal eur(double value) {
        return BigDecimal.valueOf(value);
    }

    private static PlanResult plan(SimulationResult result, PlanId id) {
        return result.plans().stream().filter(p -> p.planId() == id).findFirst().orElseThrow();
    }

    private static YearlySnapshot mortgageYear(SimulationResult result, int year) {
        return plan(result, PlanId.MORTGAGE_AND_INVEST).yearlySnapshots().get(year);
    }

    @Test
    void computesTheFrenchInstalment() {
        // Reference value: 200,000 at 3% over 30 years is 843.21 a month.
        assertThat(new Mortgage(200_000, 0.03, 30).payment()).isCloseTo(843.21, within(0.005));
        assertThat(new Mortgage(120_000, 0, 10).payment()).isCloseTo(1_000, within(0.005));
    }

    @Test
    void bothPlansTieWhenMoneyIsFreeAndNothingGrows() {
        SimulationResult result = service.simulate(request(110_000, 1_000, 0, 30, 0, 0));

        // House 100,000 plus 1,000 a month for 60 months.
        assertThat(result.horizons().get(0).cashNetWorth()).isEqualByComparingTo("160000");
        assertThat(result.horizons()).allSatisfy(h -> {
            assertThat(h.difference()).isEqualByComparingTo("0");
            assertThat(h.winner()).isNull();
        });
    }

    @Test
    void withoutReturnsTheMortgageLosesExactlyItsInterest() {
        SimulationResult result = service.simulate(request(110_000, 1_000, 0.03, 30, 0, 0));

        PlanResult mortgage = plan(result, PlanId.MORTGAGE_AND_INVEST);
        assertThat(mortgage.totalInterestPaid()).isPositive();
        assertThat(result.horizons().get(2).difference()).isEqualByComparingTo(mortgage.totalInterestPaid().negate());
        assertThat(result.horizons().get(2).winner()).isEqualTo(PlanId.CASH_PURCHASE);
    }

    @Test
    void bothPlansStartWithTheSameNetWorth() {
        SimulationResult result = service.simulate(request(130_000, 1_000, 0.03, 25, 0.06, 5_000));

        assertThat(result.plans()).allSatisfy(p ->
                assertThat(p.yearlySnapshots().get(0).netWorth()).isEqualByComparingTo("120000"));
        assertThat(plan(result, PlanId.CASH_PURCHASE).initialInvestment()).isEqualByComparingTo("15000");
        assertThat(plan(result, PlanId.MORTGAGE_AND_INVEST).initialInvestment()).isEqualByComparingTo("95000");
    }

    @Test
    void investsTheFreedInstalmentOnceTheMortgageEnds() {
        // 80,000 at 0% over 5 years: 1,333.33 a month out of a 1,500 budget.
        SimulationResult result = service.simulate(request(110_000, 1_500, 0, 5, 0, 0));

        assertThat(mortgageYear(result, 5).investments().subtract(mortgageYear(result, 4).investments()))
                .isEqualByComparingTo("2000");
        assertThat(mortgageYear(result, 5).mortgageDebt()).isEqualByComparingTo("0");
        assertThat(mortgageYear(result, 6).investments().subtract(mortgageYear(result, 5).investments()))
                .isEqualByComparingTo("18000");
    }

    @Test
    void theHousePriceEvolutionDoesNotChangeTheComparison() {
        SimulationResult flat = service.simulate(request(130_000, 1_000, 0.03, 25, 0.06, 0, 0));
        SimulationResult rising = service.simulate(request(130_000, 1_000, 0.03, 25, 0.06, 0, 0.05));

        for (int i = 0; i < 3; i++) {
            assertThat(rising.horizons().get(i).difference().doubleValue())
                    .isCloseTo(flat.horizons().get(i).difference().doubleValue(), within(0.011));
        }
    }

    @Test
    void plansTieAtTheBreakEvenReturn() {
        SimulationRequest base = request(130_000, 1_000, 0.03, 25, 0.06, 0);
        service.simulate(base).horizons().forEach(horizon -> {
            double breakEven = horizon.breakEvenReturn().doubleValue();
            assertThat(breakEven).isGreaterThan(0.03); // Tax makes the hurdle higher than the loan rate.

            // The rate is rounded to 0.01 points, so check that the winner flips around it.
            int i = horizon.term().ordinal();
            assertThat(service.simulate(request(130_000, 1_000, 0.03, 25, breakEven - 0.0002, 0))
                    .horizons().get(i).difference()).isNegative();
            assertThat(service.simulate(request(130_000, 1_000, 0.03, 25, breakEven + 0.0002, 0))
                    .horizons().get(i).difference()).isPositive();
        });
    }

    @Test
    void usesTheBufferFirstAndThenSellsInvestments() {
        // 80,000 at 0% over 10 years is 666.67 a month: 166.67 short, 2,000 a year.
        SimulationResult result = service.simulate(request(130_000, 500, 0, 10, 0, 3_000));

        assertThat(mortgageYear(result, 1).cash()).isEqualByComparingTo("1000");
        assertThat(mortgageYear(result, 1).investments()).isEqualByComparingTo("97000");
        assertThat(mortgageYear(result, 2).cash()).isEqualByComparingTo("0");
        assertThat(mortgageYear(result, 2).investments()).isEqualByComparingTo("96000");
    }

    @Test
    void worseMarketsHurtTheMortgagePlan() {
        var scenarios = service.simulate(request(130_000, 1_000, 0.03, 25, 0.05, 0)).scenarios();
        double[] atYear30 = scenarios.stream()
                .mapToDouble(s -> s.differences().get(2).amount().doubleValue()).toArray();

        assertThat(atYear30[0]).isLessThan(atYear30[1]); // pessimistic < base
        assertThat(atYear30[1]).isLessThan(atYear30[2]); // base < optimistic
        assertThat(atYear30[3]).isLessThan(atYear30[1]); // early crash < base
    }

    @Test
    void flagsScenariosThatRunOutOfMoney() {
        // No income: the 80,000 kept invested has to pay the whole mortgage by itself.
        var scenarios = service.simulate(request(110_000, 0, 0.03, 25, 0.05, 0)).scenarios();

        assertThat(scenarios.get(1).affordable()).isTrue();
        assertThat(scenarios.get(0).affordable()).isFalse();
        assertThat(scenarios.get(0).differences()).isEmpty();
    }

    @Test
    void rejectsPlansTheMoneyCannotCover() {
        assertThatThrownBy(() -> service.simulate(request(109_000, 1_000, 0.03, 25, 0.05, 0)))
                .isInstanceOfSatisfying(InsufficientFundsException.class,
                        e -> assertThat(e.getReason()).isEqualTo(Reason.CANNOT_BUY_IN_CASH));
        assertThatThrownBy(() -> service.simulate(request(110_000, 0, 0.03, 25, 0, 0)))
                .isInstanceOfSatisfying(InsufficientFundsException.class,
                        e -> assertThat(e.getReason()).isEqualTo(Reason.CANNOT_PAY_INSTALMENTS));
    }
}
