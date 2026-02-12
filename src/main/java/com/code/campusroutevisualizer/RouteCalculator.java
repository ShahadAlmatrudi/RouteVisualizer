package com.code.campusroutevisualizer;

import java.util.List; import java.util.Map;

public interface RouteCalculator {
    List<Building> orderStops(List<Course> courses, Map<String, Building> buildingMap);
    double totalDistance(List<Building> ordered);
}
