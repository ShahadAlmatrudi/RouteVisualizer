package com.code.campusroutevisualizer;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Reads the registrar's schedule sheet. Sections with no fixed time, such as internships, are left out. */
public final class ExcelScheduleReader {
    private static final DataFormatter FORMATTER = new DataFormatter();

    private ExcelScheduleReader() { }

    public static List<Course> read(InputStream excel) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(excel)) {
            Sheet sheet = workbook.getSheetAt(0);
            Map<String, Integer> columns = readHeader(sheet.getRow(sheet.getFirstRowNum()));
            List<Course> courses = new ArrayList<>();
            for (int i = sheet.getFirstRowNum() + 1; i <= sheet.getLastRowNum(); i++) {
                if (sheet.getRow(i) != null) readRow(sheet.getRow(i), columns, courses);
            }
            return courses;
        }
    }

    private static Map<String, Integer> readHeader(Row header) throws IOException {
        Map<String, Integer> columns = new HashMap<>();
        for (Cell cell : header) {
            columns.put(FORMATTER.formatCellValue(cell).trim().toUpperCase(Locale.ROOT), cell.getColumnIndex());
        }
        for (String name : List.of("CRN", "COURSE", "SEC", "TITLE", "M_ACT", "DAYS1", "START1", "END1", "BLDG", "ROOM")) {
            if (!columns.containsKey(name)) throw new IOException("The schedule has no " + name + " column");
        }
        return columns;
    }

    private static void readRow(Row row, Map<String, Integer> columns, List<Course> courses) {
        String crn = text(row, columns, "CRN");
        LocalTime start = parseTime(text(row, columns, "START1"));
        LocalTime end = parseTime(text(row, columns, "END1"));
        if (crn.isEmpty() || start == null || end == null) return;
        for (Day day : parseDays(text(row, columns, "DAYS1"))) {
            courses.add(new Course(crn, text(row, columns, "COURSE"), text(row, columns, "TITLE"),
                    text(row, columns, "SEC"), text(row, columns, "M_ACT"), day, start, end,
                    text(row, columns, "BLDG"), text(row, columns, "ROOM")));
        }
    }

    private static String text(Row row, Map<String, Integer> columns, String name) {
        Cell cell = row.getCell(columns.get(name));
        return cell == null ? "" : FORMATTER.formatCellValue(cell).trim();
    }

    /** "0830" or "830" becomes 08:30. Anything else gives null. */
    static LocalTime parseTime(String raw) {
        if (!raw.matches("\\d{3,4}")) return null;
        int value = Integer.parseInt(raw);
        int hour = value / 100, minute = value % 100;
        return hour < 24 && minute < 60 ? LocalTime.of(hour, minute) : null;
    }

    /** "UTR" becomes Sunday, Tuesday and Thursday. */
    static List<Day> parseDays(String raw) {
        List<Day> days = new ArrayList<>();
        for (Day day : Day.values()) if (raw.toUpperCase(Locale.ROOT).contains(day.name())) days.add(day);
        return days;
    }
}
