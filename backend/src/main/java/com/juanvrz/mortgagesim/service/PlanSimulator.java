package com.juanvrz.mortgagesim.service;

import com.juanvrz.mortgagesim.model.SimulationRequest;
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
                   double latentTax, double outsideMoney, double interestPaid) {
        double netWorth() {
            return property - debt + cash + investments - latentTax - outsideMoney;
        }
    }

    /** @param fundsRunOutYear first year that needed outside money, or null if none did */
    record Run(double monthlyPayment, Integer fundsRunOutYear, List<YearEnd> years) {
        double netWorthAt(int year) {
            return years.get(year).netWorth();
        }
    }

    private PlanSimulator() {}

    static Run run(SimulationRequest request, double loan, Market market) {
        double price = request.housePrice().doubleValue();
        double appreciation = request.propertyAppreciation().doubleValue();

        double upfront = price * (1 + request.purchaseCostsRate().doubleValue()) - loan;
        double left = request.initialSavings().doubleValue() - upfront;
        if (left < -0.005) {
            throw new InsufficientFundsException("Initial savings do not cover the purchase");
        }
        left = Math.max(0, left);

        Mortgage mortgage = new Mortgage(loan, request.mortgageRate().doubleValue(), request.mortgageYears());
        // Without a loan there are no instalments to reserve money for.
        double cash = loan > 0 ? Math.min(left, request.instalmentReserve().doubleValue()) : 0;
        Portfolio portfolio = new Portfolio();
        portfolio.buy(left - cash);
        // Instalments the savings could not pay. They are charged at what that money would have
        // earned invested; otherwise the mortgage plan would be getting it for free.
        Portfolio outside = new Portfolio();
        Integer fundsRunOutYear = null;

        List<YearEnd> years = new ArrayList<>();
        years.add(new YearEnd(price, loan, portfolio.value(), cash, 0, 0, 0));

        for (int year = 1; year <= request.simulationYears(); year++) {
            portfolio.startYear();
            double annualReturn = year == 1 ? market.firstYearReturn() : market.laterReturn();
            double monthlyReturn = Math.pow(1 + annualReturn, 1.0 / 12) - 1;
            double interest = 0;

            for (int month = 0; month < 12; month++) {
                portfolio.grow(monthlyReturn);
                outside.grow(monthlyReturn);

                double due = loan > 0 ? mortgage.paymentDue() : 0;
                interest += mortgage.payInstalment();
                double fromCash = Math.min(cash, due);
                cash -= fromCash;
                due -= fromCash;
                if (due > 0) {
                    due -= portfolio.sellForNet(due);
                }
                if (due > 0.005) {
                    outside.buy(due);
                    fundsRunOutYear = fundsRunOutYear == null ? Integer.valueOf(year) : fundsRunOutYear;
                }
                if (mortgage.isRepaid() && cash > 0) {
                    portfolio.buy(cash); // The reserve has done its job.
                    cash = 0;
                }
            }
            years.add(new YearEnd(price * Math.pow(1 + appreciation, year), mortgage.debt(), portfolio.value(),
                    cash, portfolio.latentTax(), outside.valueAfterTax(), interest));
        }
        return new Run(mortgage.payment(), fundsRunOutYear, years);
    }
}
