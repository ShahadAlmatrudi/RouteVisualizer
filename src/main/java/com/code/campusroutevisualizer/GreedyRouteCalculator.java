package com.code.campusroutevisualizer;

import java.util.*;
public final class GreedyRouteCalculator implements RouteCalculator {
    @Override public List<Building> orderStops(List<Course> courses, Map<String, Building> map) {
        List<Building> stops = new ArrayList<>(); Set<String> seen = new HashSet<>();
        for (Course c: courses){ Building b = map.get(c.building()); if(b!=null && seen.add(b.code())) stops.add(b); }
        if (stops.isEmpty()) return stops;
        List<Building> ordered = new ArrayList<>(); Building cur = stops.remove(0); ordered.add(cur);
        while(!stops.isEmpty()){ Building best = stops.get(0); double bd = dist(cur,best);
            for (Building x: stops){ double d = dist(cur,x); if(d<bd){bd=d; best=x;} }
            ordered.add(best); stops.remove(best); cur = best; }
        return ordered;
    }
    @Override public double totalDistance(List<Building> ordered){
        double s=0; for(int i=1;i<ordered.size();i++) s+=dist(ordered.get(i-1),ordered.get(i)); return s;
    }
    private static double dist(Building a, Building b){ double dx=a.x()-b.x(), dy=a.y()-b.y(); return Math.hypot(dx,dy);
    }
}