package com.tippool.calculator;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class TipCalculatorTest {
    @Test
    public void fullAndHalfCountsAreIncludedInPool() {
        TipCalculator.Result result = TipCalculator.calculate(
                new BigDecimal("700.00"),
                Arrays.asList(
                        new TipCalculator.Role("Server/Bartender", 10, 4, 1),
                        new TipCalculator.Role("Barback", 6, 1, 0),
                        new TipCalculator.Role("Runner", 5, 1, 0),
                        new TipCalculator.Role("Busser", 4, 1, 0)
                )
        );

        assertEquals("60", result.totalPoints.stripTrailingZeros().toPlainString());
        assertEquals("11.66666667", result.pointValue.toPlainString());
        assertEquals("116.67", result.payouts.get(0).fullPerPerson.toPlainString());
        assertEquals("58.33", result.payouts.get(0).halfPerPerson.toPlainString());
    }
}
