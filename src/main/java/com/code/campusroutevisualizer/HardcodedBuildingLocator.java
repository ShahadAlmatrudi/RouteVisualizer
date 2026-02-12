package com.code.campusroutevisualizer;

import java.util.Map;


public final class HardcodedBuildingLocator implements BuildingLocator {

    @Override
    public Map<String, Building> map() {
        return Map.ofEntries(

                Map.entry("22", new Building("22", 566, 484)),
                Map.entry("24", new Building("24", 589, 575)),
                Map.entry("59", new Building("59", 481, 268)),
                Map.entry("68", new Building("68", 405, 157)),
                Map.entry("6",  new Building("6", 381, 287)),
                Map.entry("7",  new Building("7", 379, 340)),
                Map.entry("14", new Building("14", 324, 430)),
                Map.entry("15", new Building("15", 216, 342)),
                Map.entry("4",  new Building("4", 286, 180)),
                Map.entry("5",  new Building("5", 331, 218)),
                Map.entry("3",  new Building("3", 221, 163)),
                Map.entry("2",  new Building("2", 196, 141)),
                Map.entry("10", new Building("10", 462, 484)),
                Map.entry("11", new Building("11", 527, 575)),
                Map.entry("21", new Building("21", 505, 453)),
                Map.entry("9",  new Building("9", 458, 423)),
                Map.entry("8",  new Building("8", 445, 372)),
                Map.entry("17", new Building("17", 389, 402)),
                Map.entry("25", new Building("25", 615, 607)),
                Map.entry("18", new Building("18", 365, 498)),
                Map.entry("19", new Building("19", 385, 532)),
                Map.entry("20", new Building("20", 418, 565))




        );
    }
}
