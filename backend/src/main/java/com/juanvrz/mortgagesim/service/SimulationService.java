package com.juanvrz.mortgagesim.service;

import com.juanvrz.mortgagesim.model.HorizonComparison;
import com.juanvrz.mortgagesim.model.HorizonComparison.Term;
import com.juanvrz.mortgagesim.model.PlanId;
import com.juanvrz.mortgagesim.model.PlanResult;
import com.juanvrz.mortgagesim.model.ScenarioResult;
import com.juanvrz.mortgagesim.model.ScenarioResult.Difference;
import com.juanvrz.mortgagesim.model.ScenarioResult.Scenario;
import com.juanvrz.mortgagesim.model.SimulationRequest;
import com.juanvrz.mortgagesim.model.SimulationResult;
import com.juanvrz.mortgagesim.model.YearlySnapshot;
import com.juanvrz.mortgagesim.service.PlanSimulator.Market;
import com.juanvrz.mortgagesim.service.PlanSimulator.Run;
import com.juanvrz.mortgagesim.service.PlanSimulator.YearEnd;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;

/** Compares paying in cash with taking a mortgage and investing the difference. */
@Service
public class SimulationService {

    static final double SCENARIO_SPREAD = 0.03;
    static final double CRASH_RETURN = -0.35;
    private static final double MIN_BREAK_EVEN = -0.10;
    private static final double MAX_BREAK_EVEN = 0.30;

    public SimulationResult simulate(SimulationRequest request) {
        double loan = request.housePrice().doubleValue() * (1 - request.downPaymentRate().doubleValue());
        double annualReturn = request.investmentReturn().doubleValue();

        Run cash = PlanSimulator.run(request, 0, Market.steady(annualReturn));
        Run mortgage = PlanSimulator.run(request, loan, Market.steady(annualReturn));

        List<Term> terms = Arrays.stream(Term.values())
                .filter(term -> term.years() <= request.simulationYears())
                .toList();

        return new SimulationResult(
                euros(mortgage.monthlyPayment()),
                euros(loan),
                List.of(toResult(PlanId.CASH_PURCHASE, cash), toResult(PlanId.MORTGAGE_AND_INVEST, mortgage)),
                terms.stream().map(term -> compare(request, loan, term, cash, mortgage)).toList(),
                List.of(
                        scenario(request, loan, terms, Scenario.PESSIMISTIC, Market.steady(annualReturn - SCENARIO_SPREAD)),
                        scenario(request, loan, terms, Scenario.BASE, Market.steady(annualReturn)),
                        scenario(request, loan, terms, Scenario.OPTIMISTIC, Market.steady(annualReturn + SCENARIO_SPREAD)),
                        scenario(request, loan, terms, Scenario.EARLY_CRASH, new Market(CRASH_RETURN, annualReturn))));
    }

    private static HorizonComparison compare(SimulationRequest request, double loan, Term term, Run cash, Run mortgage) {
        int years = term.years();
        double difference = mortgage.netWorthAt(years) - cash.netWorthAt(years);
        PlanId winner = Math.abs(difference) < 1 ? null
                : difference > 0 ? PlanId.MORTGAGE_AND_INVEST : PlanId.CASH_PURCHASE;
        return new HorizonComparison(term, years,
                euros(cash.netWorthAt(years)),
                euros(mortgage.netWorthAt(years)),
                euros(difference),
                euros(difference / Math.pow(1 + request.inflation().doubleValue(), years)),
                winner,
                breakEvenReturn(request, loan, years));
    }

    private static ScenarioResult scenario(SimulationRequest request, double loan, List<Term> terms,
                                           Scenario scenario, Market market) {
        List<Difference> differences = List.of();
        boolean affordable = true;
        try {
            Run cash = PlanSimulator.run(request, 0, market);
            Run mortgage = PlanSimulator.run(request, loan, market);
            differences = terms.stream()
                    .map(term -> new Difference(term.years(),
                            euros(mortgage.netWorthAt(term.years()) - cash.netWorthAt(term.years()))))
                    .toList();
        } catch (InsufficientFundsException e) {
            affordable = false;
        }
        return new ScenarioResult(scenario, rate(market.laterReturn()), affordable, differences);
    }

    /** Bisection: the mortgage plan holds more investments, so a higher return favours it. */
    private static BigDecimal breakEvenReturn(SimulationRequest request, double loan, int years) {
        double low = MIN_BREAK_EVEN;
        double high = MAX_BREAK_EVEN;
        if (mortgageAdvantage(request, loan, years, low) > 0 || mortgageAdvantage(request, loan, years, high) < 0) {
            return null;
        }
        for (int i = 0; i < 40; i++) {
            double middle = (low + high) / 2;
            if (mortgageAdvantage(request, loan, years, middle) < 0) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return rate(high);
    }

    private static double mortgageAdvantage(SimulationRequest request, double loan, int years, double annualReturn) {
        Market market = Market.steady(annualReturn);
        try {
            return PlanSimulator.run(request, loan, market).netWorthAt(years)
                    - PlanSimulator.run(request, 0, market).netWorthAt(years);
        } catch (InsufficientFundsException e) {
            return Double.NEGATIVE_INFINITY; // Running out of money counts as losing.
        }
    }

    private static PlanResult toResult(PlanId id, Run run) {
        List<YearlySnapshot> snapshots = new ArrayList<>();
        for (int year = 0; year < run.years().size(); year++) {
            YearEnd end = run.years().get(year);
            snapshots.add(new YearlySnapshot(year, euros(end.property()), euros(end.debt()),
                    euros(end.investments()), euros(end.cash()), euros(end.latentTax()),
                    euros(end.interestPaid()), euros(end.netWorth())));
        }
        return new PlanResult(id,
                snapshots.get(0).investments(),
                euros(run.years().stream().mapToDouble(YearEnd::interestPaid).sum()),
                snapshots.get(snapshots.size() - 1).netWorth(),
                snapshots);
    }

    private static BigDecimal euros(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal rate(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP);
    }
}
