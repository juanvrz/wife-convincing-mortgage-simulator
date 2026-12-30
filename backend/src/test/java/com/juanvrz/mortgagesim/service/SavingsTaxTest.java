package com.juanvrz.mortgagesim.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SavingsTaxTest {

    @ParameterizedTest
    @CsvSource({
            "-500, 0",
            "0, 0",
            "6000, 1140",
            "10000, 1980",     // 6,000 x 19% + 4,000 x 21%
            "400000, 101880"   // 1,140 + 9,240 + 34,500 + 27,000 + 30,000
    })
    void appliesEachBracket(double gain, double expected) {
        assertThat(SavingsTax.on(gain)).isCloseTo(expected, within(0.001));
    }

    @ParameterizedTest
    @CsvSource({"1000, 0.5, 0", "30000, 0.4, 5000", "500000, 0.9, 0", "1000, 0, 0", "1000, 0.5, 350000"})
    void grossSaleLeavesTheRequestedNetAmount(double net, double gainShare, double realised) {
        double gross = SavingsTax.grossSaleFor(net, gainShare, realised);
        assertThat(gross - SavingsTax.onExtra(gross * gainShare, realised)).isCloseTo(net, within(0.001));
    }

    @Test
    void salesInTheSameYearShareTheBrackets() {
        Portfolio portfolio = new Portfolio();
        portfolio.buy(50_000);
        portfolio.grow(1); // Worth 100,000 with a 50,000 gain.
        double taxBefore = portfolio.latentTax();
        portfolio.sellForNet(10_000);
        portfolio.sellForNet(10_000);
        // However it is split, everything sold within a year is taxed the same.
        assertThat(portfolio.value() - portfolio.latentTax()).isCloseTo(100_000 - taxBefore - 20_000, within(0.001));
    }
}
