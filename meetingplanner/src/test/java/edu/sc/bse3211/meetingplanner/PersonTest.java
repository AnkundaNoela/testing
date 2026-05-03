package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

public class PersonTest {

    private Person person;

    @Before
    public void setUp() {
        person = new Person("Namugga Martha");
    }

    // -------------------------------------------------------
    // NORMAL CASES - should PASS
    // -------------------------------------------------------

    @Test
    public void testConstructor_setsName() {
        assertEquals("Namugga Martha", person.getName());
    }

    @Test
    public void testDefaultConstructor_emptyName() {
        assertEquals("", new Person().getName());
    }

    @Test
    public void testAddMeeting_valid() throws TimeConflictException {
        Meeting m = new Meeting(5, 20, 10, 12);
        m.setDescription("Standup");
        person.addMeeting(m);
        assertTrue(person.isBusy(5, 20, 10, 12));
    }

    @Test
    public void testIsBusy_falseOnEmptyDay() throws TimeConflictException {
        assertFalse(person.isBusy(5, 20, 10, 12));
    }

    @Test
    public void testIsBusy_trueAfterMeeting() throws TimeConflictException {
        Meeting m = new Meeting(5, 20, 10, 12);
        m.setDescription("Standup");
        person.addMeeting(m);
        assertTrue(person.isBusy(5, 20, 10, 12));
    }

    @Test
    public void testRemoveMeeting() throws TimeConflictException {
        Meeting m = new Meeting(5, 20, 10, 12);
        m.setDescription("Standup");
        person.addMeeting(m);
        person.removeMeeting(5, 20, 0);
        assertFalse(person.isBusy(5, 20, 10, 12));
    }

    @Test
    public void testGetMeeting_returnsCorrectMeeting() throws TimeConflictException {
        Meeting m = new Meeting(5, 20, 10, 12);
        m.setDescription("Standup");
        person.addMeeting(m);
        assertEquals(m, person.getMeeting(5, 20, 0));
    }

    @Test
    public void testPrintAgenda_day_notNull() {
        assertNotNull(person.printAgenda(5, 20));
    }

    @Test
    public void testPrintAgenda_month_notNull() {
        assertNotNull(person.printAgenda(5));
    }

    @Test
    public void testConflictExceptionMessage_containsPersonName() throws TimeConflictException {
        Meeting m1 = new Meeting(5, 20, 10, 14);
        m1.setDescription("First");
        person.addMeeting(m1);
        try {
            Meeting m2 = new Meeting(5, 20, 12, 16);
            m2.setDescription("Second");
            person.addMeeting(m2);
            fail("Expected TimeConflictException");
        } catch (TimeConflictException e) {
            assertTrue("Exception message should mention person name",
                e.getMessage().contains("Namugga Martha"));
        }
    }

    // -------------------------------------------------------
    // VALID REJECTIONS - should PASS
    // -------------------------------------------------------

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_conflictRejected() throws TimeConflictException {
        Meeting m1 = new Meeting(5, 20, 10, 14);
        m1.setDescription("First");
        Meeting m2 = new Meeting(5, 20, 12, 16);
        m2.setDescription("Second");
        person.addMeeting(m1);
        person.addMeeting(m2);
    }

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_invalidMonthRejected() throws TimeConflictException {
        Meeting m = new Meeting(0, 20, 10, 12);
        m.setDescription("X");
        person.addMeeting(m);
    }

    // -------------------------------------------------------
    // BUG: Person cannot book meetings in December
    // because Calendar.checkTimes uses >= 12
    // This test should PASS but FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug_personCannotBookDecember() {
        try {
            Meeting m = new Meeting(12, 15, 10, 12);
            m.setDescription("Year end party");
            person.addMeeting(m);
            assertTrue("Person should be busy in December",
                person.isBusy(12, 15, 10, 12));
        } catch (TimeConflictException e) {
            fail("BUG: Person cannot book meeting in December (month 12). " +
                 "Fix: change >= 12 to > 12 in Calendar.checkTimes().");
        }
    }

    // -------------------------------------------------------
    // BUG: getMeeting with invalid month crashes
    // This test should PASS but FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug_getMeetingInvalidMonthCrashes() {
        try {
            person.getMeeting(99, 1, 0);
            fail("Should have thrown error for invalid month 99");
        } catch (IndexOutOfBoundsException e) {
            fail("BUG: getMeeting crashed with IndexOutOfBoundsException. " +
                 "Fix: add date validation to getMeeting().");
        } catch (Exception e) {
            // graceful error - acceptable
        }
    }

    // -------------------------------------------------------
    // BUG: removeMeeting with invalid month crashes
    // This test should PASS but FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug_removeMeetingInvalidMonthCrashes() {
        try {
            person.removeMeeting(99, 1, 0);
            fail("Should have thrown error for invalid month 99");
        } catch (IndexOutOfBoundsException e) {
            fail("BUG: removeMeeting crashed with IndexOutOfBoundsException. " +
                 "Fix: add date validation to removeMeeting().");
        } catch (Exception e) {
            // graceful error - acceptable
        }
    }
}
