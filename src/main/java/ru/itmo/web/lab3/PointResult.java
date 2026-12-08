package ru.itmo.web.lab3;

import java.io.Serializable;

public final class PointResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String x;
    private final String y;
    private final String r;
    private final boolean hit;

    PointResult(PointInput point, boolean hit) {
        x = point.x().toPlainString();
        y = point.y().toPlainString();
        r = point.r().toPlainString();
        this.hit = hit;
    }

    public String getX() {
        return x;
    }

    public String getY() {
        return y;
    }

    public String getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }
}
