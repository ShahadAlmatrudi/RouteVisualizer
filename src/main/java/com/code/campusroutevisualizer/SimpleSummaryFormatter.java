package com.code.campusroutevisualizer;

import java.util.HashSet; import java.util.List;
public final class SimpleSummaryFormatter implements SummaryFormatter {
    @Override public String format(Day day, List<Course> courses, List<Building> stops, double distance){
        StringBuilder sb=new StringBuilder();
        sb.append("Selected Day: ").append(day).append("\n");
        sb.append("Number of Courses = ").append(courses.size()).append("\n");
        int i=1; for (Course c: courses) sb.append(i++).append("- ").append(c.title()).append(" (").append(c.building()).append(")\n");
        sb.append("\nNumber of Different Buildings = ").append(new HashSet<>(stops).size()).append("\n");
        sb.append("Distance Traveled = ").append(Math.round(distance)).append(" m\n");
        return sb.toString();
    }
}
