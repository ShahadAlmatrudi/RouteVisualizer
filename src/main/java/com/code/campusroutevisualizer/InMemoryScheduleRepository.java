package com.code.campusroutevisualizer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Keeps the whole schedule in memory, grouped by CRN. */
public final class InMemoryScheduleRepository implements ScheduleRepository {
    private final Map<String, List<Course>> sections = new LinkedHashMap<>();

    public InMemoryScheduleRepository(List<Course> courses) {
        for (Course course : courses) sections.computeIfAbsent(course.crn(), crn -> new ArrayList<>()).add(course);
    }

    @Override
    public List<Course> findByCrn(String crn) { return List.copyOf(sections.getOrDefault(crn, List.of())); }

    @Override
    public List<Course> search(String text, int limit) {
        String query = text.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) return List.of();
        String compactQuery = query.replace(" ", "");
        return sections.values().stream()
                .map(meetings -> meetings.get(0))
                .filter(course -> course.crn().startsWith(query)
                        || compact(course.code()).startsWith(compactQuery)
                        || course.title().toLowerCase(Locale.ROOT).contains(query))
                .limit(limit)
                .toList();
    }

    /** "SWE 316" and "swe316" should both match. */
    private static String compact(String code) { return code.toLowerCase(Locale.ROOT).replace(" ", ""); }
}
