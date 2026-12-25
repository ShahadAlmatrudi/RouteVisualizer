package com.code.campusroutevisualizer;

import java.time.Duration;

/** The walk from one class to the next. The distance is only known when both buildings are on the map. */
public record Leg(Course from, Course to, boolean distanceKnown, double meters, int walkMinutes) {

    /** Minutes between the end of one class and the start of the next. Negative if they overlap. */
    public long gapMinutes() { return Duration.between(from.end(), to.start()).toMinutes(); }

    public boolean overlaps() { return to.start().isBefore(from.end()); }

    /** True when the walk takes as long as the break, or longer. */
    public boolean isTight() { return meters > 0 && walkMinutes >= gapMinutes(); }
}
