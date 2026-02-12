package com.code.campusroutevisualizer;

import javafx.scene.image.Image;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;


public final class AppController {

    // Following the Encapsulation: collaborators are private & final
    private final MainView view;
    private final ScheduleRepository repo;
    private final RouteCalculator router;
    private final BuildingLocator locator;
    private final Renderer renderer;
    private final SummaryFormatter formatter;
    private final double pxToMeter; // configuration injected


    public AppController(MainView view,
                         ScheduleRepository repo,
                         RouteCalculator router,
                         BuildingLocator locator,
                         Renderer renderer,
                         double pxToMeter) {
        this(view, repo, router, locator, renderer, pxToMeter, new SimpleSummaryFormatter());
    }
    // OCP: works against interfaces; can swap any dependency without code changes here
    public AppController(MainView view,
                         ScheduleRepository repo,
                         RouteCalculator router,
                         BuildingLocator locator,
                         Renderer renderer,
                         double pxToMeter,
                         SummaryFormatter formatter) {
        this.view = Objects.requireNonNull(view, "view");
        this.repo = Objects.requireNonNull(repo, "repo");
        this.router = Objects.requireNonNull(router, "router");
        this.locator = Objects.requireNonNull(locator, "locator");
        this.renderer = Objects.requireNonNull(renderer, "renderer");
        this.pxToMeter = pxToMeter;
        this.formatter = Objects.requireNonNull(formatter, "formatter");

        // SRP: Controller wires the UI event to one method—no UI building here
        // Hook the visualize button via the view’s small API
        this.view.onVisualize(this::onVisualize);

        // Ensure no stray click-probes remain
        this.view.disableMapClicks();
    }

    /** Main action: read inputs, get courses, order, draw, summarize. */
    // SRP: Single operation that orchestrates the flow end-to-end.
    private void onVisualize() {
        try {
            // 1) Read inputs from the view
            Set<String> crns = parseCrns(view.getCrnInput());
            Day day = view.selectedDay();
            // 2) Repo: get courses for the selected day and given CRNs
            List<Course> courses = repo.findByCrnsAndDay(crns, day);
            // 3) Preserve user-entered CRN order
            Map<String,Integer> orderIndex = new LinkedHashMap<>();
            int idx = 0; for (String crn : crns) orderIndex.put(crn.trim(), idx++);
            courses.sort(Comparator.comparingInt(c -> orderIndex.getOrDefault(c.crn(), Integer.MAX_VALUE)));
            // 4) Build stops in that order
            List<Building> stops = new ArrayList<>();
            for (Course c : courses) {
                Building b = locator.map().get(c.building());
                if (b != null) stops.add(b);
            }
            // 5) Render
            renderer.drawBackground(0, 0);
            renderer.drawRoute(stops);
            // 6) Distance via router (pixels) → convert to meters
            double distMeters = router.totalDistance(stops) * pxToMeter;
            // 7) Summary into the view
            view.setResultsText(formatter.format(day, courses, stops, Math.round(distMeters)));

        } catch (Exception ex) {
            view.setResultsText("Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    //  helpers (encapsulated parsing)
    private static Set<String> parseCrns(String raw) {
        if (raw == null || raw.isBlank()) return Set.of();
        return Arrays.stream(raw.trim().split("[,\\s]+"))
                .filter(s -> !s.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }



}
