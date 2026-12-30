package com.juanvrz.mortgagesim.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import com.juanvrz.mortgagesim.model.PlanId;
import com.juanvrz.mortgagesim.model.PlanResult;
import com.juanvrz.mortgagesim.model.SimulationRequest;
import com.juanvrz.mortgagesim.model.SimulationResult;
import com.juanvrz.mortgagesim.model.YearlySnapshot;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SimulationServiceTest {

    private final SimulationService service = new SimulationService();

    /** 100,000 house, 10% costs, 20% down payment (so an 80,000 loan), no inflation, 30 years. */
    private static SimulationRequest request(double savings, double mortgageRate, int mortgageYears,
                                             double investmentReturn, double reserve) {
        return request(savings, mortgageRate, mortgageYears, investmentReturn, reserve, 0);
    }

    private static SimulationRequest request(double savings, double mortgageRate, int mortgageYears,
                                             double investmentReturn, double reserve, double appreciation) {
        return new SimulationRequest(eur(100_000), eur(0.10), eur(savings), eur(0.20), eur(mortgageRate),
                mortgageYears, eur(investmentReturn), eur(appreciation), eur(0), eur(reserve), 30);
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
        SimulationResult result = service.simulate(request(110_000, 0, 30, 0, 0));

        assertThat(result.horizons()).allSatisfy(h -> {
            assertThat(h.cashNetWorth()).isEqualByComparingTo("100000");
            assertThat(h.difference()).isEqualByComparingTo("0");
            assertThat(h.winner()).isNull();
        });
    }

    @Test
    void withoutReturnsTheMortgageLosesExactlyItsInterest() {
        SimulationResult result = service.simulate(request(110_000, 0.03, 30, 0, 0));

        PlanResult mortgage = plan(result, PlanId.MORTGAGE_AND_INVEST);
        assertThat(mortgage.totalInterestPaid()).isPositive();
        assertThat(result.horizons().get(2).difference()).isEqualByComparingTo(mortgage.totalInterestPaid().negate());
        assertThat(result.horizons().get(2).winner()).isEqualTo(PlanId.CASH_PURCHASE);
    }

    @Test
    void investsEverythingLeftOnDayOneExceptTheMortgageReserve() {
        SimulationResult result = service.simulate(request(130_000, 0.03, 25, 0.06, 5_000));

        assertThat(result.plans()).allSatisfy(p ->
                assertThat(p.yearlySnapshots().get(0).netWorth()).isEqualByComparingTo("120000"));
        assertThat(plan(result, PlanId.CASH_PURCHASE).initialInvestment()).isEqualByComparingTo("20000");
        assertThat(plan(result, PlanId.MORTGAGE_AND_INVEST).initialInvestment()).isEqualByComparingTo("95000");
        assertThat(mortgageYear(result, 0).cash()).isEqualByComparingTo("5000");
    }

    @Test
    void neverAddsMoneyToTheCashPlan() {
        SimulationResult result = service.simulate(request(130_000, 0.03, 25, 0, 5_000));

        assertThat(plan(result, PlanId.CASH_PURCHASE).yearlySnapshots()).allSatisfy(year ->
                assertThat(year.investments()).isEqualByComparingTo("20000"));
    }

    @Test
    void paysFromTheReserveFirstAndThenSellsInvestments() {
        // 80,000 at 0% over 10 years is 8,000 a year.
        SimulationResult result = service.simulate(request(130_000, 0, 10, 0, 12_000));

        assertThat(mortgageYear(result, 1).cash()).isEqualByComparingTo("4000");
        assertThat(mortgageYear(result, 1).investments()).isEqualByComparingTo("88000");
        assertThat(mortgageYear(result, 2).cash()).isEqualByComparingTo("0");
        assertThat(mortgageYear(result, 2).investments()).isEqualByComparingTo("84000");
    }

    @Test
    void investsWhatIsLeftOfTheReserveWhenTheMortgageEnds() {
        // The 90,000 reserve pays 80,000 over 5 years.
        SimulationResult result = service.simulate(request(120_000, 0, 5, 0, 90_000));

        assertThat(mortgageYear(result, 4).investments()).isEqualByComparingTo("0");
        assertThat(mortgageYear(result, 5).investments()).isEqualByComparingTo("10000");
        assertThat(mortgageYear(result, 5).cash()).isEqualByComparingTo("0");
    }

    @Test
    void chargesInstalmentsPaidWithOutsideMoney() {
        // 80,000 at 3% over 25 years is 379.37 a month: 80,000 lasts 210 months, into year 18.
        SimulationResult result = service.simulate(request(110_000, 0.03, 25, 0, 0));

        PlanResult mortgage = plan(result, PlanId.MORTGAGE_AND_INVEST);
        assertThat(mortgage.fundsRunOutYear()).isEqualTo(18);
        assertThat(mortgageYear(result, 17).outsideMoney()).isEqualByComparingTo("0");
        // Everything paid (loan plus interest) minus the 80,000 there was.
        assertThat(mortgageYear(result, 25).outsideMoney()).isEqualByComparingTo(mortgage.totalInterestPaid());
    }

    @Test
    void theHousePriceEvolutionDoesNotChangeTheComparison() {
        SimulationResult flat = service.simulate(request(130_000, 0.03, 25, 0.06, 0, 0));
        SimulationResult rising = service.simulate(request(130_000, 0.03, 25, 0.06, 0, 0.05));

        for (int i = 0; i < 3; i++) {
            assertThat(rising.horizons().get(i).difference().doubleValue())
                    .isCloseTo(flat.horizons().get(i).difference().doubleValue(), within(0.011));
        }
    }

    @Test
    void plansTieAtTheBreakEvenReturn() {
        service.simulate(request(130_000, 0.03, 25, 0.06, 10_000)).horizons().forEach(horizon -> {
            double breakEven = horizon.breakEvenReturn().doubleValue();
            assertThat(breakEven).isGreaterThan(0.03); // Tax and the idle reserve raise the hurdle.

            // The rate is rounded to 0.01 points, so check that the winner flips around it.
            int i = horizon.term().ordinal();
            assertThat(service.simulate(request(130_000, 0.03, 25, breakEven - 0.0002, 10_000))
                    .horizons().get(i).difference()).isNegative();
            assertThat(service.simulate(request(130_000, 0.03, 25, breakEven + 0.0002, 10_000))
                    .horizons().get(i).difference()).isPositive();
        });
    }

    @Test
    void worseMarketsHurtTheMortgagePlan() {
        var scenarios = service.simulate(request(130_000, 0.03, 25, 0.05, 0)).scenarios();
        double[] atYear30 = scenarios.stream()
                .mapToDouble(s -> s.differences().get(2).amount().doubleValue()).toArray();

        assertThat(atYear30[0]).isLessThan(atYear30[1]); // pessimistic < base
        assertThat(atYear30[1]).isLessThan(atYear30[2]); // base < optimistic
        assertThat(atYear30[3]).isLessThan(atYear30[1]); // early crash < base
    }

    @Test
    void rejectsSavingsThatCannotBuyTheHouse() {
        assertThatThrownBy(() -> service.simulate(request(109_000, 0.03, 25, 0.05, 0)))
                .isInstanceOf(InsufficientFundsException.class);
    }
}
