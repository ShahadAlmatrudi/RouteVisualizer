package com.code.campusroutevisualizer;

import java.util.Objects;

public final class Building {
    private final String code;
    private final double x;
    private final double y;

    public Building(String code, double x, double y) {
        this.code = Objects.requireNonNull(code, "code");
        this.x = x;
        this.y = y;
    }

    public String code() { return code; }
    public String name() { return code; }
    public double x()    { return x; }
    public double y()    { return y; }

    @Override public String toString() { return code + " (" + x + ", " + y + ")"; }

    // equality & hashCode by code ONLY (domain identity)
    @Override public int hashCode() { return code.hashCode(); }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != Building.class) return false;
        Building other = (Building) o;
        return code.equals(other.code);
    }
}
