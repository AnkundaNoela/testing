package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

public class CalendarTest {

    private Calendar calendar;

    @Before
    public void setUp() {
        calendar = new Calendar();
    }

    // -------------------------------------------------------
    // NORMAL CASES - these should PASS (correct behaviour)
    // -------------------------------------------------------

    @Test
    public void testAddMeeting_validHoliday() {
        try {
            Meeting janan = new Meeting(2, 16, "Janan Luwum");
            calendar.addMeeting(janan);
            assertTrue(calendar.isBusy(2, 16, 0, 23));
        } catch (TimeConflictException e) {
            fail("Valid meeting should not throw: " + e.getMessage());
        }
    }

    @Test
    public void testAddMeeting_validMeeting() throws TimeConflictException {
        Meeting m = new Meeting(3, 15, 9, 11);
        m.setDescription("Team sync");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(3, 15, 9, 11));
    }

    @Test
    public void testAddMeeting_twoNonOverlapping() throws TimeConflictException {
        Meeting m1 = new Meeting(3, 15, 8, 10);
        m1.setDescription("First");
        Meeting m2 = new Meeting(3, 15, 11, 13);
        m2.setDescription("Second");
        calendar.addMeeting(m1);
        calendar.addMeeting(m2);
        assertEquals(m1, calendar.getMeeting(3, 15, 0));
        assertEquals(m2, calendar.getMeeting(3, 15, 1));
    }

    @Test
    public void testIsBusy_falseWhenEmpty() throws TimeConflictException {
        assertFalse(calendar.isBusy(5, 10, 9, 11));
    }

    @Test
    public void testIsBusy_trueAfterMeeting() throws TimeConflictException {
        Meeting m = new Meeting(5, 10, 9, 12);
        m.setDescription("Sync");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(5, 10, 9, 11));
    }

    @Test
    public void testIsBusy_falseForDifferentTime() throws TimeConflictException {
        Meeting m = new Meeting(5, 10, 14, 16);
        m.setDescription("Sync");
        calendar.addMeeting(m);
        assertFalse(calendar.isBusy(5, 10, 9, 12));
    }

    @Test
    public void testRemoveMeeting() throws TimeConflictException {
        Meeting m = new Meeting(6, 5, 10, 12);
        m.setDescription("Sync");
        calendar.addMeeting(m);
        calendar.removeMeeting(6, 5, 0);
        assertFalse(calendar.isBusy(6, 5, 10, 12));
    }

    @Test
    public void testClearSchedule() throws TimeConflictException {
        Meeting m = new Meeting(6, 5, 10, 12);
        m.setDescription("Sync");
        calendar.addMeeting(m);
        calendar.clearSchedule(6, 5);
        assertFalse(calendar.isBusy(6, 5, 10, 12));
    }

    @Test
    public void testAddMeeting_atMidnight() throws TimeConflictException {
        Meeting m = new Meeting(3, 15, 0, 1);
        m.setDescription("Early");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(3, 15, 0, 1));
    }

    @Test
    public void testAddMeeting_atEndOfDay() throws TimeConflictException {
        Meeting m = new Meeting(3, 15, 22, 23);
        m.setDescription("Late");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(3, 15, 22, 23));
    }

    @Test
    public void testPrintAgenda_day() {
        String agenda = calendar.printAgenda(3, 15);
        assertNotNull(agenda);
        assertTrue(agenda.contains("3/15"));
    }

    @Test
    public void testPrintAgenda_month() {
        assertNotNull(calendar.printAgenda(3));
    }

    // -------------------------------------------------------
    // VALID REJECTION TESTS - these should PASS
    // (code correctly rejects bad input)
    // -------------------------------------------------------

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_monthZeroRejected() throws TimeConflictException {
        Meeting m = new Meeting(0, 15, 9, 11);
        m.setDescription("X");
        calendar.addMeeting(m);
    }

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_dayZeroRejected() throws TimeConflictException {
        Meeting m = new Meeting(3, 0, 9, 11);
        m.setDescription("X");
        calendar.addMeeting(m);
    }

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_dayThirtyTwoRejected() throws TimeConflictException {
        Meeting m = new Meeting(3, 32, 9, 11);
        m.setDescription("X");
        calendar.addMeeting(m);
    }

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_startAfterEndRejected() throws TimeConflictException {
        Meeting m = new Meeting(3, 15, 14, 9);
        m.setDescription("X");
        calendar.addMeeting(m);
    }

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_negativeHourRejected() throws TimeConflictException {
        Meeting m = new Meeting(3, 15, -1, 9);
        m.setDescription("X");
        calendar.addMeeting(m);
    }

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_hourOver23Rejected() throws TimeConflictException {
        Meeting m = new Meeting(3, 15, 9, 24);
        m.setDescription("X");
        calendar.addMeeting(m);
    }

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_overlapRejected() throws TimeConflictException {
        Meeting m1 = new Meeting(3, 15, 9, 12);
        m1.setDescription("First");
        Meeting m2 = new Meeting(3, 15, 10, 14);
        m2.setDescription("Second");
        calendar.addMeeting(m1);
        calendar.addMeeting(m2);
    }

    @Test(expected = TimeConflictException.class)
    public void testIsBusy_monthZeroRejected() throws TimeConflictException {
        calendar.isBusy(0, 10, 9, 11);
    }

    // -------------------------------------------------------
    // BUG 1: December (month 12) is WRONGLY rejected
    // checkTimes uses >= 12 instead of > 12
    // This test should PASS but it FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug1_decemberShouldBeAccepted() {
        try {
            Meeting m = new Meeting(12, 15, 10, 12);
            m.setDescription("Christmas party");
            calendar.addMeeting(m);
            // If we get here, bug is fixed
            assertTrue(calendar.isBusy(12, 15, 10, 12));
        } catch (TimeConflictException e) {
            fail("BUG 1: December (month 12) was wrongly rejected. " +
                    "Fix: change >= 12 to > 12 in checkTimes(). Error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    // BUG 2: Feb 29 is pre-blocked but can still be booked
    // addMeeting skips "Day does not exist" entries when
    // checking conflicts, so the block is ignored
    // This test should PASS but it FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug2_feb29ShouldBeRejected() {
        try {
            Meeting m = new Meeting(2, 29, 9, 11);
            m.setDescription("Should not exist");
            calendar.addMeeting(m);
            fail("BUG 2: Feb 29 was accepted but it does not exist. " +
                    "Fix: remove the description skip check in addMeeting().");
        } catch (TimeConflictException e) {
            // This is what SHOULD happen - test passes when bug is fixed
        }
    }

    // -------------------------------------------------------
    // BUG 3: April 31 is pre-blocked but can still be booked
    // Same root cause as Bug 2
    // This test should PASS but it FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug3_apr31ShouldBeRejected() {
        try {
            Meeting m = new Meeting(4, 31, 9, 11);
            m.setDescription("Should not exist");
            calendar.addMeeting(m);
            fail("BUG 3: April 31 was accepted but it does not exist. " +
                    "Fix: remove the description skip check in addMeeting().");
        } catch (TimeConflictException e) {
            // This is what SHOULD happen - test passes when bug is fixed
        }
    }

    // -------------------------------------------------------
    // BUG 4: getMeeting does no date validation
    // Passing invalid month crashes with IndexOutOfBoundsException
    // instead of a proper error message
    // This test should PASS but it FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug4_getMeetingInvalidMonthShouldNotCrash() {
        try {
            calendar.getMeeting(99, 1, 0);
            fail("BUG 4: getMeeting accepted invalid month 99.");
        } catch (IndexOutOfBoundsException e) {
            fail("BUG 4: getMeeting crashed with IndexOutOfBoundsException. " +
                    "Fix: add date validation to getMeeting().");
        } catch (Exception e) {
            // Any other exception means it handled it gracefully - good
        }
    }

    // -------------------------------------------------------
    // BUG 5: removeMeeting does no date validation
    // Same crash issue as getMeeting
    // This test should PASS but it FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug5_removeMeetingInvalidMonthShouldNotCrash() {
        try {
            calendar.removeMeeting(99, 1, 0);
            fail("BUG 5: removeMeeting accepted invalid month 99.");
        } catch (IndexOutOfBoundsException e) {
            fail("BUG 5: removeMeeting crashed with IndexOutOfBoundsException. " +
                    "Fix: add date validation to removeMeeting().");
        } catch (Exception e) {
            // Any other exception means it handled it gracefully - good
        }
    }

    // -------------------------------------------------------
    // BUG 6: Same hour meetings rejected (start == end)
    // checkTimes uses >= instead of >
    // A one hour slot like 9-9 should be allowed
    // This test should PASS but it FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug6_sameHourMeetingShouldBeAccepted() {
        try {
            Calendar.checkTimes(3, 15, 9, 9);
            // If we get here, bug is fixed
        } catch (TimeConflictException e) {
            fail("BUG 6: Same hour meeting (start=9, end=9) was rejected. " +
                    "Fix: change >= mEnd to > mEnd in checkTimes().");
        }
    }

    // -------------------------------------------------------
    // BUG 7: Meeting.toString() crashes with NPE
    // when room or attendees are null
    // This test should PASS but it FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug7_meetingToStringShouldNotCrash() {
        Meeting m = new Meeting(3, 15, 9, 11);
        m.setDescription("Test");
        try {
            String s = m.toString();
            assertNotNull(s);
        } catch (NullPointerException e) {
            fail("BUG 7: Meeting.toString() crashed with NPE because room " +
                    "and attendees are null. Fix: add null checks in toString().");
        }
    }

    // -------------------------------------------------------
    // MONTH/DAY VALIDITY TESTS
    // "30 days have September, April, June and November,
    // all the rest have 31, except February"
    // -------------------------------------------------------

    // --- 30-day months: day 31 should be REJECTED ---
    // These tests should PASS but FAIL - exposing the bug
    // (pre-blocking is bypassed by the description skip)

    @Test
    public void testBug_june31ShouldBeRejected() {
        try {
            Meeting m = new Meeting(6, 31, 9, 11);
            m.setDescription("Invalid");
            calendar.addMeeting(m);
            fail("BUG: June 31 was accepted. June only has 30 days.");
        } catch (TimeConflictException e) {
            // correct
        }
    }

    @Test
    public void testBug_september31ShouldBeRejected() {
        try {
            Meeting m = new Meeting(9, 31, 9, 11);
            m.setDescription("Invalid");
            calendar.addMeeting(m);
            fail("BUG: September 31 was accepted. September only has 30 days.");
        } catch (TimeConflictException e) {
            // correct
        }
    }

    // --- Day 30 on 30-day months should be ACCEPTED ---

    @Test
    public void testJune30ShouldBeAccepted() throws TimeConflictException {
        Meeting m = new Meeting(6, 30, 9, 11);
        m.setDescription("Valid");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(6, 30, 9, 11));
    }

    @Test
    public void testSeptember30ShouldBeAccepted() throws TimeConflictException {
        Meeting m = new Meeting(9, 30, 9, 11);
        m.setDescription("Valid");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(9, 30, 9, 11));
    }

    // --- 31-day months: day 31 should be ACCEPTED ---

    @Test
    public void testJanuary31ShouldBeAccepted() throws TimeConflictException {
        Meeting m = new Meeting(1, 31, 9, 11);
        m.setDescription("Valid");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(1, 31, 9, 11));
    }

    @Test
    public void testMarch31ShouldBeAccepted() throws TimeConflictException {
        Meeting m = new Meeting(3, 31, 9, 11);
        m.setDescription("Valid");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(3, 31, 9, 11));
    }

    @Test
    public void testOctober31ShouldBeAccepted() throws TimeConflictException {
        Meeting m = new Meeting(10, 31, 9, 11);
        m.setDescription("Valid");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(10, 31, 9, 11));
    }

    // --- February: only 28 days in 2026 (not a leap year) ---
    // These tests should PASS but FAIL - exposing the bug

    @Test
    public void testFeb28ShouldBeAccepted() throws TimeConflictException {
        Meeting m = new Meeting(2, 28, 9, 11);
        m.setDescription("Valid");
        calendar.addMeeting(m);
        assertTrue(calendar.isBusy(2, 28, 9, 11));
    }

    @Test
    public void testBug_feb29ShouldBeRejected_notLeapYear() {
        try {
            Meeting m = new Meeting(2, 29, 9, 11);
            m.setDescription("Invalid");
            calendar.addMeeting(m);
            fail("BUG: Feb 29 accepted but 2026 is not a leap year.");
        } catch (TimeConflictException e) {
            // correct
        }
    }

    @Test
    public void testBug_feb30ShouldBeRejected() {
        try {
            Meeting m = new Meeting(2, 30, 9, 11);
            m.setDescription("Invalid");
            calendar.addMeeting(m);
            fail("BUG: Feb 30 accepted. February never has 30 days.");
        } catch (TimeConflictException e) {
            // correct
        }
    }

    @Test
    public void testBug_feb31ShouldBeRejected() {
        try {
            Meeting m = new Meeting(2, 31, 9, 11);
            m.setDescription("Invalid");
            calendar.addMeeting(m);
            fail("BUG: Feb 31 accepted. February never has 31 days.");
        } catch (TimeConflictException e) {
            // correct
        }
    }

    // --- December 31 should be ACCEPTED (also blocked by the >= 12 bug) ---

    @Test
    public void testBug_december31ShouldBeAccepted() {
        try {
            Meeting m = new Meeting(12, 31, 9, 11);
            m.setDescription("New Years Eve");
            calendar.addMeeting(m);
            assertTrue(calendar.isBusy(12, 31, 9, 11));
        } catch (TimeConflictException e) {
            fail("BUG: December 31 rejected. Fix >= 12 to > 12 in checkTimes().");
        }
    }
}
