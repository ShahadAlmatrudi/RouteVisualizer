package com.code.campusroutevisualizer;

import java.util.List;

/** Finds sections in the university schedule. */
public interface ScheduleRepository {
    /** Every weekly meeting of a section, or an empty list if there is no such CRN. */
    List<Course> findByCrn(String crn);

    /** One meeting per matching section. Matches a CRN, a course code or words in the title. */
    List<Course> search(String text, int limit);
}
