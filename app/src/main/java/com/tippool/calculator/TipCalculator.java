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
        public final int fullCount;
        public final int halfCount;

        public Role(String name, int points, int fullCount, int halfCount) {
            this.name = name;
            this.points = points;
            this.fullCount = fullCount;
            this.halfCount = halfCount;
        }
    }

    public static final class Payout {
        public final Role role;
        public final BigDecimal fullPerPerson;
        public final BigDecimal halfPerPerson;
        public final BigDecimal roleTotal;

        Payout(Role role, BigDecimal fullPerPerson, BigDecimal halfPerPerson, BigDecimal roleTotal) {
            this.role = role;
            this.fullPerPerson = fullPerPerson;
            this.halfPerPerson = halfPerPerson;
            this.roleTotal = roleTotal;
        }
    }

    public static final class Result {
        public final BigDecimal totalPoints;
        public final BigDecimal pointValue;
        public final List<Payout> payouts;

        Result(BigDecimal totalPoints, BigDecimal pointValue, List<Payout> payouts) {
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

        BigDecimal totalPoints = BigDecimal.ZERO;
        for (Role role : roles) {
            if (role.fullCount < 0 || role.halfCount < 0) {
                throw new IllegalArgumentException("Staff counts cannot be negative.");
            }

            BigDecimal fullPoints = BigDecimal.valueOf((long) role.points * role.fullCount);
            BigDecimal halfPoints = BigDecimal.valueOf(role.points)
                    .divide(BigDecimal.valueOf(2), 8, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(role.halfCount));
            totalPoints = totalPoints.add(fullPoints).add(halfPoints);
        }

        if (totalPoints.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Enter at least one staff member.");
        }

        BigDecimal pointValue = cash.divide(totalPoints, 8, RoundingMode.HALF_UP);
        List<Payout> payouts = new ArrayList<>();

        for (Role role : roles) {
            if (role.fullCount == 0 && role.halfCount == 0) continue;

            BigDecimal exactFullPerPerson = pointValue.multiply(BigDecimal.valueOf(role.points));
            BigDecimal exactHalfPerPerson = exactFullPerPerson.divide(BigDecimal.valueOf(2), 8, RoundingMode.HALF_UP);
            BigDecimal fullTotal = exactFullPerPerson.multiply(BigDecimal.valueOf(role.fullCount));
            BigDecimal halfTotal = exactHalfPerPerson.multiply(BigDecimal.valueOf(role.halfCount));

            payouts.add(new Payout(
                    role,
                    exactFullPerPerson.setScale(2, RoundingMode.HALF_UP),
                    exactHalfPerPerson.setScale(2, RoundingMode.HALF_UP),
                    fullTotal.add(halfTotal).setScale(2, RoundingMode.HALF_UP)
            ));
        }

        return new Result(totalPoints, pointValue, payouts);
    }
}
