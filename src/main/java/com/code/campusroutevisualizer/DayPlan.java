package com.code.campusroutevisualizer;

import java.util.List;

/** One day's classes in time order, the walks between them, and the classes the map cannot show. */
public record DayPlan(Day day, List<Course> classes, List<Leg> legs, List<Course> notOnMap) {
    public double totalMeters() { return legs.stream().mapToDouble(Leg::meters).sum(); }
    public int totalWalkMinutes() { return legs.stream().mapToInt(Leg::walkMinutes).sum(); }
}
