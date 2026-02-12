package com.code.campusroutevisualizer;

import java.util.List;

public interface Renderer {
    void drawBackground(double width, double height);
    void drawRoute(List<Building> ordered);
}
