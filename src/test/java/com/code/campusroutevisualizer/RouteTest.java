package com.code.campusroutevisualizer;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RouteTest {

    private static Course course(String crn, String building, String start, String end) {
        return new Course(crn, "SWE " + crn, "Title " + crn, "01", "LEC", Day.U,
                LocalTime.parse(start), LocalTime.parse(end), building, "1");
    }

    private static RouteCalculator calculator() throws IOException {
        return new TimeOrderedRouteCalculator(new CsvBuildingLocator(MainApp.class.getResourceAsStream("buildings.csv")));
    }

    @Test
    void visitsClassesByTimeNotByTheOrderTheyWereAdded() throws IOException {
        DayPlan plan = calculator().plan(List.of(course("2", "59", "10:00", "10:50"), course("1", "22", "08:00", "08:50")), Day.U);
        assertEquals("1", plan.classes().get(0).crn());
        assertEquals(70, plan.legs().get(0).gapMinutes());
        assertFalse(plan.legs().get(0).isTight());
        assertTrue(plan.totalMeters() > 150 && plan.totalMeters() < 600);
    }

    @Test
    void warnsWhenTheBreakIsShorterThanTheWalk() throws IOException {
        DayPlan plan = calculator().plan(List.of(course("1", "26", "08:00", "08:50"), course("2", "25", "08:55", "09:45")), Day.U);
        assertTrue(plan.legs().get(0).isTight());
        assertFalse(plan.legs().get(0).overlaps());
    }

    @Test
    void sameBuildingNeedsNoWalk() throws IOException {
        DayPlan plan = calculator().plan(List.of(course("1", "59", "08:00", "08:50"), course("2", "59", "09:00", "09:50")), Day.U);
        assertEquals(0.0, plan.totalMeters());
        assertFalse(plan.legs().get(0).isTight());
    }

    @Test
    void reportsBuildingsThatAreNotOnTheMap() throws IOException {
        DayPlan plan = calculator().plan(List.of(course("1", "22", "08:00", "08:50"),
                course("2", "63", "08:30", "09:50"), course("3", "24", "10:00", "10:50")), Day.U);
        assertEquals(3, plan.classes().size());
        assertEquals("2", plan.notOnMap().get(0).crn());
        assertTrue(plan.legs().stream().noneMatch(Leg::distanceKnown));
        assertTrue(plan.legs().get(0).overlaps());
    }
}
