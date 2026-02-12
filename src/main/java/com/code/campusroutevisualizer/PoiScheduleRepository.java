package com.code.campusroutevisualizer;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Reads courses from an .xlsx into Course objects.
 * SRP: only Excel -> domain objects. OCP: add header synonyms in one place.
 */
public final class PoiScheduleRepository implements ScheduleRepository {

    private final List<Course> all;

    /**
     * @param excelStream InputStream to "schedule.xlsx" from resources
     */
    public PoiScheduleRepository(InputStream excelStream) throws IOException {
        if (excelStream == null) {
            throw new IOException("Excel resource not found. Make sure the file is in resources and the path is correct.");
        }
        try (Workbook wb = new XSSFWorkbook(excelStream)) {
            Sheet sheet = wb.getSheetAt(0); // first sheet
            if (sheet == null) throw new IOException("No sheet found in workbook.");


// Map header text -> column index (normalized)
            Map<String,Integer> col = headerIndex(sheet);
            System.out.println("Detected headers (normalized): " + col.keySet()); //  debug

// REQUIRED (with synonyms that match your sheet)
            int iCRN   = any(col, "crn");
            int iBld   = any(col, "bldg");
            int iDays  = any(col, "days1");
            int iStart = any(col, "start1");
            int iEnd   = any(col, "end1");

// TITLE / COURSE: accept both; prefer Title, fall back to Course
            int iTitle = anyOptional(col, "title");
            int iCourse= anyOptional(col, "course");

// OPTIONAL (read but not required)
            int iDept  = anyOptional(col, "dept");
            int iRoom  = anyOptional(col, "room");
            int iSec   = anyOptional(col, "sec");
            int iTerm  = anyOptional(col, "term");
            int iAct   = anyOptional(col, "mact");
            int iInstr = anyOptional(col, "instr");

            List<Course> list = new ArrayList<>();

            for (int r = sheet.getFirstRowNum()+1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String crn    = cell(row, iCRN);
                String bld    = cell(row, iBld);
                String days   = cell(row, iDays);
                String start  = cell(row, iStart);
                String end    = cell(row, iEnd);

                // pick a title: prefer Title, else Course, else empty
                String title  = (iTitle  >= 0 ? cell(row, iTitle)  : "");
                String course = (iCourse >= 0 ? cell(row, iCourse) : "");
                if (title.isBlank()) title = course;

                // read optionals (parsed but not used in Course yet)
                String dept   = (iDept  >= 0 ? cell(row, iDept)  : "");
                String room   = (iRoom  >= 0 ? cell(row, iRoom)  : "");
                String sec    = (iSec   >= 0 ? cell(row, iSec)   : "");
                String term   = (iTerm  >= 0 ? cell(row, iTerm)  : "");
                String act    = (iAct   >= 0 ? cell(row, iAct)   : "");
                String instr  = (iInstr >= 0 ? cell(row, iInstr) : "");

                if (crn.isBlank() || bld.isBlank() || days.isBlank()) continue;

                // one Course per meeting day (U/M/T/W/R)
                for (Day d : parseDays(days)) {
                    list.add(new Course(crn.trim(), title, bld.trim(), d, start, end));
                    // if later you extend Course, you already have dept/room/sec/term/act/instr here
                }
            }

            this.all = List.copyOf(list);

        }
    }

    @Override
    public List<Course> findByCrnsAndDay(Set<String> crns, Day day) {
        List<Course> out = new ArrayList<>();
        for (Course c : all) {
            if (crns.contains(c.crn()) && c.day() == day) out.add(c);
        }
        return out;
    }

    // ---------- helpers ----------

    private static Map<String,Integer> headerIndex(Sheet sheet) throws IOException {
        Row header = sheet.getRow(sheet.getFirstRowNum());
        if (header == null) throw new IOException("Missing header row.");
        Map<String,Integer> idx = new HashMap<>();
        for (Cell c : header) {
            String key = norm(cellText(c));
            if (!key.isBlank()) idx.put(key, c.getColumnIndex());
        }
        return idx;
    }

    private static int require(Map<String,Integer> idx, String key) throws IOException {
        Integer i = idx.get(norm(key));
        if (i == null) throw new IOException("Required column missing: " + key);
        return i;
    }

    private static int any(Map<String,Integer> idx, String... keys) throws IOException {
        for (String k : keys) {
            Integer i = idx.get(norm(k));
            if (i != null) return i;
        }
        throw new IOException("Required column missing (any of): " + String.join(", ", keys));
    }

    private static int anyOptional(Map<String,Integer> idx, String... keys) {
        for (String k : keys) {
            Integer i = idx.get(norm(k));
            if (i != null) return i;
        }
        return -1;
    }

    private static String cell(Row row, int col) {
        Cell c = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return c == null ? "" : cellText(c).trim();
    }

    private static String cellText(Cell c) {
        if (c == null) return "";
        if (c.getCellType() == CellType.NUMERIC) {
            double v = c.getNumericCellValue();
            long asLong = (long) v;
            if (v == asLong) return Long.toString(asLong); // avoid scientific notation
            return new DataFormatter().formatCellValue(c);
        }
        return new DataFormatter().formatCellValue(c);
    }

    /** normalize header keys: lowercase + remove spaces, underscores, dashes, parentheses, etc. */
    private static String norm(String s) {
        return s.toLowerCase().replaceAll("\\s+","").replaceAll("[^a-z0-9]", "");
    }

    /** Convert a Days cell (e.g., "UT", "MWF") to individual Day values. */
    private static List<Day> parseDays(String raw) {
        List<Day> out = new ArrayList<>();
        String s = raw.trim().toUpperCase();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case 'U' -> out.add(Day.U);
                case 'M' -> out.add(Day.M);
                case 'T' -> out.add(Day.T);
                case 'W' -> out.add(Day.W);
                case 'R' -> out.add(Day.R);
                default  -> { /* ignore */ }
            }
        }
        return out;
    }
}
