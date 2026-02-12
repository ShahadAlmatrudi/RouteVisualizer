package com.code.campusroutevisualizer;

import java.io.IOException; import java.util.List; import java.util.Set;

public interface ScheduleRepository {
    List<Course> findByCrnsAndDay(Set<String> crns, Day day) throws IOException;
}
