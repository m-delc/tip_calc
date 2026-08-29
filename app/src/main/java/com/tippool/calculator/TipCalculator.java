package com.tippool.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TipCalculator {
    public static final class Role {
        public final String name;
        public final int points;
        public final int count;

        public Role(String name, int points, int count) {
            this.name = name;
            this.points = points;
            this.count = count;
        }
    }

    public static final class Payout {
        public final Role role;
        public final BigDecimal perPerson;
        public final BigDecimal roleTotal;

        Payout(Role role, BigDecimal perPerson, BigDecimal roleTotal) {
            this.role = role;
            this.perPerson = perPerson;
            this.roleTotal = roleTotal;
        }
    }

    public static final class Result {
        public final int totalPoints;
        public final BigDecimal pointValue;
        public final List<Payout> payouts;

        Result(int totalPoints, BigDecimal pointValue, List<Payout> payouts) {
            this.totalPoints = totalPoints;
            this.pointValue = pointValue;
            this.payouts = Collections.unmodifiableList(payouts);
        }
    }

    private TipCalculator() {}

    public static Result calculate(BigDecimal cash, List<Role> roles) {
        if (cash == null || cash.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cash must be zero or greater.");
        }

        int totalPoints = 0;
        for (Role role : roles) {
            if (role.count < 0) throw new IllegalArgumentException("Staff counts cannot be negative.");
            totalPoints += role.points * role.count;
        }
        if (totalPoints <= 0) {
            throw new IllegalArgumentException("Enter at least one person working.");
        }

        BigDecimal pointValue = cash.divide(BigDecimal.valueOf(totalPoints), 8, RoundingMode.HALF_UP);
        List<Payout> payouts = new ArrayList<>();
        for (Role role : roles) {
            if (role.count == 0) continue;
            BigDecimal exactPerPerson = pointValue.multiply(BigDecimal.valueOf(role.points));
            BigDecimal perPerson = exactPerPerson.setScale(2, RoundingMode.HALF_UP);
            BigDecimal roleTotal = exactPerPerson.multiply(BigDecimal.valueOf(role.count)).setScale(2, RoundingMode.HALF_UP);
            payouts.add(new Payout(role, perPerson, roleTotal));
        }
        return new Result(totalPoints, pointValue, payouts);
    }
}
