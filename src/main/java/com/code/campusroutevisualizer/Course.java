package com.code.campusroutevisualizer;

import java.time.LocalTime;

/** One meeting of a course section on one day. A section that meets three days has three of these. */
public record Course(String crn, String code, String title, String section, String type,
                     Day day, LocalTime start, LocalTime end, String building, String room) {
}
