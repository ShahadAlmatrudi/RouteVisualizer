package com.code.campusroutevisualizer;

/** A teaching day. The names are the letters used in the university schedule. */
public enum Day {
    U("Sunday"), M("Monday"), T("Tuesday"), W("Wednesday"), R("Thursday");

    private final String label;

    Day(String label) { this.label = label; }

    public String label() { return label; }
    public String shortLabel() { return label.substring(0, 3); }
}
