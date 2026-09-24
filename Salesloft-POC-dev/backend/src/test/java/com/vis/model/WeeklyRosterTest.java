package com.vis.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class WeeklyRosterTest {

    @Test
    void setWeekIdentifier_isoWeekString_derivesMondayStartAndSundayEnd() {
        WeeklyRoster roster = new WeeklyRoster();

        roster.setWeekIdentifier("2026-W31");

        LocalDate weekStart = roster.getWeekStartDate();
        assertNotNull(weekStart, "weekStartDate must be populated from an ISO week identifier");
        assertEquals(java.time.DayOfWeek.MONDAY, weekStart.getDayOfWeek());
        assertEquals(LocalDate.of(2026, 7, 27), weekStart);
        assertEquals(LocalDate.of(2026, 8, 2), roster.getWeekEndDate());
    }

    @Test
    void setWeekIdentifier_plainIsoDate_stillSupported() {
        WeeklyRoster roster = new WeeklyRoster();

        roster.setWeekIdentifier("2026-07-27");

        assertEquals(LocalDate.of(2026, 7, 27), roster.getWeekStartDate());
        assertEquals(LocalDate.of(2026, 8, 2), roster.getWeekEndDate());
    }

    @Test
    void setWeekIdentifier_unparseableValue_throwsInsteadOfLeavingDatesNull() {
        WeeklyRoster roster = new WeeklyRoster();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> roster.setWeekIdentifier("not-a-week"));

        assertTrue(ex.getMessage().contains("not-a-week"));
        assertNull(roster.getWeekStartDate());
    }

    @Test
    void getWeekIdentifier_roundTripsThroughSetter() {
        WeeklyRoster roster = new WeeklyRoster();
        roster.setWeekIdentifier("2026-W31");

        WeeklyRoster reparsed = new WeeklyRoster();
        reparsed.setWeekIdentifier(roster.getWeekIdentifier());

        assertEquals(roster.getWeekStartDate(), reparsed.getWeekStartDate());
        assertEquals(roster.getWeekEndDate(), reparsed.getWeekEndDate());
    }
}
