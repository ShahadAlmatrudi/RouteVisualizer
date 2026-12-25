package com.code.campusroutevisualizer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Reads building outlines from buildings.csv, so buildings can be added without changing code. */
public final class CsvBuildingLocator implements BuildingLocator {
    private final Map<String, Building> buildings = new LinkedHashMap<>();

    public CsvBuildingLocator(InputStream csv) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(csv, StandardCharsets.UTF_8))) {
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] parts = line.split(",");
                String[] numbers = parts[1].trim().split(" ");
                List<Building.Point> outline = new ArrayList<>();
                for (int i = 0; i + 1 < numbers.length; i += 2) {
                    outline.add(new Building.Point(Double.parseDouble(numbers[i]), Double.parseDouble(numbers[i + 1])));
                }
                buildings.put(parts[0].trim(), new Building(parts[0].trim(), List.copyOf(outline)));
            }
        }
    }

    @Override
    public Optional<Building> find(String code) { return Optional.ofNullable(buildings.get(code)); }

    @Override
    public Collection<Building> all() { return buildings.values(); }
}
