package com.code.campusroutevisualizer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Visits classes in the order they start. Distances are straight lines, so real walks are a little longer. */
public final class TimeOrderedRouteCalculator implements RouteCalculator {
    private static final double METERS_PER_MAP_UNIT = 2.36;
    private static final double METERS_PER_MINUTE = 75;

    private final BuildingLocator locator;

    public TimeOrderedRouteCalculator(BuildingLocator locator) { this.locator = locator; }

    @Override
    public DayPlan plan(Collection<Course> courses, Day day) {
        List<Course> classes = courses.stream()
                .filter(course -> course.day() == day)
                .distinct()
                .sorted(Comparator.comparing(Course::start).thenComparing(Course::end).thenComparing(Course::crn))
                .toList();

        List<Leg> legs = new ArrayList<>();
        for (int i = 1; i < classes.size(); i++) legs.add(createLeg(classes.get(i - 1), classes.get(i)));
        List<Course> notOnMap = classes.stream()
                .filter(course -> locator.find(course.building()).isEmpty())
                .toList();
        return new DayPlan(day, classes, List.copyOf(legs), notOnMap);
    }

    private Leg createLeg(Course from, Course to) {
        Optional<Building> start = locator.find(from.building());
        Optional<Building> end = locator.find(to.building());
        if (start.isEmpty() || end.isEmpty()) return new Leg(from, to, false, 0, 0);
        double meters = start.get().center().distanceTo(end.get().center()) * METERS_PER_MAP_UNIT;
        return new Leg(from, to, true, meters, (int) Math.ceil(meters / METERS_PER_MINUTE));
    }
}
