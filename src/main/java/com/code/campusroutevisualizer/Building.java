package com.code.campusroutevisualizer;

import java.util.List;

/** A campus building: its number and the corners of its outline, in map units. */
public record Building(String code, List<Point> outline) {
    public record Point(double x, double y) {
        public double distanceTo(Point other) { return Math.hypot(x - other.x, y - other.y); }
    }

    /** The centre of the outline's area, which is where the route starts and ends. */
    public Point center() {
        double area = 0, x = 0, y = 0;
        for (int i = 0; i < outline.size(); i++) {
            Point a = outline.get(i), b = outline.get((i + 1) % outline.size());
            double cross = a.x() * b.y() - b.x() * a.y();
            area += cross;
            x += (a.x() + b.x()) * cross;
            y += (a.y() + b.y()) * cross;
        }
        return new Point(x / (3 * area), y / (3 * area));
    }
}
