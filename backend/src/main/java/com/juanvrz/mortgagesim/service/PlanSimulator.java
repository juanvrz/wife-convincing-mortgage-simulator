package com.juanvrz.mortgagesim.service;

import com.juanvrz.mortgagesim.model.SimulationRequest;
import com.juanvrz.mortgagesim.service.InsufficientFundsException.Reason;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs one plan month by month. Both plans go through this same code and differ only in the
 * size of the loan, so neither can get a hidden advantage.
 */
final class PlanSimulator {

    /** @param firstYearReturn return in year one, which lets a scenario start with a crash */
    record Market(double firstYearReturn, double laterReturn) {
        static Market steady(double annualReturn) {
            return new Market(annualReturn, annualReturn);
        }
    }

    record YearEnd(double property, double debt, double investments, double cash,
                   double latentTax, double interestPaid) {
        double netWorth() {
            return property - debt + cash + investments - latentTax;
        }
    }

    record Run(double monthlyPayment, List<YearEnd> years) {
        double netWorthAt(int year) {
            return years.get(year).netWorth();
        }
    }

    private PlanSimulator() {}

    static Run run(SimulationRequest request, double loan, Market market) {
        double price = request.housePrice().doubleValue();
        double budget = request.monthlyBudget().doubleValue();
        double buffer = request.cashBuffer().doubleValue();
        double appreciation = request.propertyAppreciation().doubleValue();

        double upfront = price * (1 + request.purchaseCostsRate().doubleValue()) - loan;
        double left = request.initialSavings().doubleValue() - upfront;
        if (left < -0.005) {
            throw new InsufficientFundsException(Reason.CANNOT_BUY_IN_CASH,
                    "Initial savings do not cover the purchase");
        }
        left = Math.max(0, left);

        Mortgage mortgage = new Mortgage(loan, request.mortgageRate().doubleValue(), request.mortgageYears());
        Portfolio portfolio = new Portfolio();
        double cash = Math.min(left, buffer);
        portfolio.buy(left - cash);

        List<YearEnd> years = new ArrayList<>();
        years.add(new YearEnd(price, loan, portfolio.value(), cash, 0, 0));

        for (int year = 1; year <= request.simulationYears(); year++) {
            portfolio.startYear();
            double annualReturn = year == 1 ? market.firstYearReturn() : market.laterReturn();
            double monthlyReturn = Math.pow(1 + annualReturn, 1.0 / 12) - 1;
            double interest = 0;

            for (int month = 0; month < 12; month++) {
                portfolio.grow(monthlyReturn);
                double spare = budget - mortgage.paymentDue();
                interest += mortgage.payInstalment();

                if (spare >= 0) {
                    double toBuffer = Math.min(spare, Math.max(0, buffer - cash));
                    cash += toBuffer;
                    portfolio.buy(spare - toBuffer);
                } else {
                    double fromCash = Math.min(cash, -spare);
                    cash -= fromCash;
                    double stillNeeded = -spare - fromCash;
                    if (stillNeeded > 0 && !portfolio.sellForNet(stillNeeded)) {
                        throw new InsufficientFundsException(Reason.CANNOT_PAY_INSTALMENTS,
                                "The money runs out in year " + year + " of the mortgage");
                    }
                }
            }
            years.add(new YearEnd(price * Math.pow(1 + appreciation, year), mortgage.debt(),
                    portfolio.value(), cash, portfolio.latentTax(), interest));
        }
        return new Run(mortgage.payment(), years);
    }
}
