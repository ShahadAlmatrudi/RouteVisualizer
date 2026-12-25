package com.code.campusroutevisualizer;

import java.util.Collection;

/** Turns a student's classes into a route for one day. */
public interface RouteCalculator {
    DayPlan plan(Collection<Course> courses, Day day);
}
