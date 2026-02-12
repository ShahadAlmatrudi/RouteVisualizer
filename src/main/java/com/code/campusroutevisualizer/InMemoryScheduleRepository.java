package com.code.campusroutevisualizer;

import java.util.*;
public final class InMemoryScheduleRepository implements ScheduleRepository {
    private final List<Course> all = List.of(
            new Course("11695","SWE 316: Software Design","B22", Day.T, "10:00","10:50"),
            new Course("14313","SWE 363: Web Eng","B27", Day.T, "11:00","11:50"),
            new Course("10744","ISE 303: OR I","B59", Day.T, "12:00","12:50"),
            new Course("15375","STAT 201: Prob & Stats","B23", Day.T, "14:00","14:50")
    );
    @Override public List<Course> findByCrnsAndDay(Set<String> crns, Day day) {
        List<Course> out = new ArrayList<>();
        for (Course c : all) if (crns.contains(c.crn()) && c.day()==day) out.add(c);
        return out;
    }
}