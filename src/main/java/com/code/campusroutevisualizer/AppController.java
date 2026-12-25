package com.code.campusroutevisualizer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Connects the window to the schedule and the route calculation. */
public final class AppController {
    private static final int MAX_RESULTS = 40;
    private static final String SAMPLE_CRNS = "13602 14297 14312 13368";

    private final MainView view;
    private final MapView map;
    private final ScheduleRepository schedule;
    private final RouteCalculator calculator;
    private final Map<String, List<Course>> chosen = new LinkedHashMap<>();
    private Day day = Day.U;

    public AppController(MainView view, MapView map, ScheduleRepository schedule, RouteCalculator calculator) {
        this.view = view;
        this.map = map;
        this.schedule = schedule;
        this.calculator = calculator;
        view.onSearch(text -> view.showResults(schedule.search(text, MAX_RESULTS)));
        view.onAdd(this::add);
        view.onRemove(crn -> {
            chosen.remove(crn);
            refresh();
        });
        view.onDay(this::selectDay);
        view.onSample(this::addSample);
        view.showMessage("");
        refresh();
    }

    void addSample() { add(SAMPLE_CRNS); }

    void selectDay(Day day) {
        this.day = day;
        refresh();
    }

    void add(String crns) {
        List<String> unknown = new ArrayList<>();
        for (String crn : crns.trim().split("[,\\s]+")) {
            List<Course> meetings = schedule.findByCrn(crn);
            if (meetings.isEmpty()) unknown.add(crn);
            else chosen.put(crn, meetings);
        }
        view.showMessage(unknown.isEmpty() ? "" : "Not in this term's schedule, or no fixed time: " + String.join(", ", unknown));
        moveToDayWithClasses();
        refresh();
    }

    /** Avoids opening on an empty day when the chosen sections meet on other days. */
    private void moveToDayWithClasses() {
        if (!plan(day).classes().isEmpty()) return;
        for (Day other : Day.values()) {
            if (!plan(other).classes().isEmpty()) {
                day = other;
                return;
            }
        }
    }

    private DayPlan plan(Day day) {
        return calculator.plan(chosen.values().stream().flatMap(List::stream).toList(), day);
    }

    private void refresh() {
        DayPlan plan = plan(day);
        view.showSections(chosen.values().stream().map(meetings -> meetings.get(0)).toList());
        if (!chosen.isEmpty()) view.showDay(plan);
        map.show(plan);
    }
}
