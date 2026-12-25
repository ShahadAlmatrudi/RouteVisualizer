package com.code.campusroutevisualizer;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleTest {

    @Test
    void readsTimesAndDays() {
        assertEquals(LocalTime.of(8, 0), ExcelScheduleReader.parseTime("0800"));
        assertEquals(LocalTime.of(9, 15), ExcelScheduleReader.parseTime("915"));
        assertNull(ExcelScheduleReader.parseTime(""));
        assertNull(ExcelScheduleReader.parseTime("2560"));
        assertEquals(List.of(Day.U, Day.T, Day.R), ExcelScheduleReader.parseDays("UTR"));
    }

    @Test
    void readsAndSearchesTheRealSchedule() throws IOException {
        ScheduleRepository schedule = new InMemoryScheduleRepository(
                ExcelScheduleReader.read(MainApp.class.getResourceAsStream("schedule.xlsx")));
        assertEquals(3, schedule.findByCrn("14312").size());
        assertEquals("59", schedule.findByCrn("14312").get(0).building());
        assertTrue(schedule.findByCrn("1").isEmpty());
        assertFalse(schedule.search("swe316", 10).isEmpty());
        assertTrue(schedule.search("SWE 316", 10).stream().allMatch(course -> course.code().equals("SWE 316")));
        assertTrue(schedule.search("software", 5).size() <= 5);
    }
}
