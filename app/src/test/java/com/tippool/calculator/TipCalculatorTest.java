package com.tippool.calculator;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class TipCalculatorTest {
    @Test
    public void exampleShiftSplitsSevenHundredCorrectly() {
        TipCalculator.Result result = TipCalculator.calculate(
                new BigDecimal("700.00"),
                Arrays.asList(
                        new TipCalculator.Role("Server", 10, 4),
                        new TipCalculator.Role("Bartender", 10, 1),
                        new TipCalculator.Role("Barback", 6, 1),
                        new TipCalculator.Role("Runner", 5, 2),
                        new TipCalculator.Role("Busser", 4, 1)
                )
        );

        assertEquals(70, result.totalPoints);
        assertEquals("10.00000000", result.pointValue.toPlainString());
        assertEquals("100.00", result.payouts.get(0).perPerson.toPlainString());
        assertEquals("400.00", result.payouts.get(0).roleTotal.toPlainString());
        assertEquals("40.00", result.payouts.get(4).roleTotal.toPlainString());
    }
}
