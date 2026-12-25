package com.code.campusroutevisualizer;

import java.util.Collection;
import java.util.Optional;

/** Knows where buildings are on the campus map. */
public interface BuildingLocator {
    /** Empty when the building is not on the map. */
    Optional<Building> find(String code);
    Collection<Building> all();
}
