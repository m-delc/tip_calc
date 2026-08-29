package com.tippool.calculator;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class TipCalculatorTest {
    @Test
    public void combinedRoleAndHalfCutAreIncludedInPool() {
        TipCalculator.Result result = TipCalculator.calculate(
                new BigDecimal("730.00"),
                Arrays.asList(
                        new TipCalculator.Role("Server/Bartender", 10, 5),
                        new TipCalculator.Role("Barback", 6, 1),
                        new TipCalculator.Role("Runner", 5, 2),
                        new TipCalculator.Role("Busser", 4, 1)
                ),
                new BigDecimal("3")
        );

        assertEquals("73", result.totalPoints.toPlainString());
        assertEquals("10.00000000", result.pointValue.toPlainString());
        assertEquals("100.00", result.payouts.get(0).perPerson.toPlainString());
        assertEquals("500.00", result.payouts.get(0).roleTotal.toPlainString());
        assertEquals("30.00", result.halfCutPayout.toPlainString());
    }
}
