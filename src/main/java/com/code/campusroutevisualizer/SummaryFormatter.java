package com.code.campusroutevisualizer;

import java.util.List;
public interface SummaryFormatter {
    String format(Day day, List<Course> courses, List<Building> stops, double distanceMeters);
}