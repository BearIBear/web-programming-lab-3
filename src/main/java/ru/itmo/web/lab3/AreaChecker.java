package ru.itmo.web.lab3;

import java.math.BigDecimal;

public final class AreaChecker {
    private static final BigDecimal TWO = new BigDecimal("2");

    private AreaChecker() {
    }

    public static boolean isHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        BigDecimal halfR = r.divide(TWO);

        // прямоугольник в первой четверти
        boolean inRectangle = x.signum() >= 0 && x.compareTo(halfR) <= 0
                && y.signum() >= 0 && y.compareTo(r) <= 0;

        // наклонная сторона треугольника проходит через (0, -R) и (R/2, 0)
        BigDecimal triangleBottom = x.multiply(TWO).subtract(r);
        boolean inTriangle = x.signum() >= 0 && x.compareTo(halfR) <= 0
                && y.signum() <= 0 && y.compareTo(triangleBottom) >= 0;

        // четверть круга в третьей четверти, радиус R/2
        BigDecimal distanceSquared = x.multiply(x).add(y.multiply(y));
        boolean inCircle = x.signum() <= 0 && y.signum() <= 0
                && distanceSquared.compareTo(halfR.multiply(halfR)) <= 0;

        return inRectangle || inTriangle || inCircle;
    }
}
