package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

public class RoomTest {

    private Room room;

    @Before
    public void setUp() {
        room = new Room("LLT6A");
    }

    // -------------------------------------------------------
    // NORMAL CASES - should PASS
    // -------------------------------------------------------

    @Test
    public void testConstructor_setsID() {
        assertEquals("LLT6A", room.getID());
    }

    @Test
    public void testDefaultConstructor_emptyID() {
        assertEquals("", new Room().getID());
    }

    @Test
    public void testAddMeeting_valid() throws TimeConflictException {
        Meeting m = new Meeting(3, 10, 9, 11);
        m.setDescription("Lecture");
        room.addMeeting(m);
        assertTrue(room.isBusy(3, 10, 9, 11));
    }

    @Test
    public void testIsBusy_falseWhenEmpty() throws TimeConflictException {
        assertFalse(room.isBusy(3, 10, 9, 11));
    }

    @Test
    public void testIsBusy_falseForDifferentTime() throws TimeConflictException {
        Meeting m = new Meeting(3, 10, 9, 11);
        m.setDescription("Lecture");
        room.addMeeting(m);
        assertFalse(room.isBusy(3, 10, 13, 15));
    }

    @Test
    public void testRemoveMeeting() throws TimeConflictException {
        Meeting m = new Meeting(3, 10, 9, 12);
        m.setDescription("Class");
        room.addMeeting(m);
        room.removeMeeting(3, 10, 0);
        assertFalse(room.isBusy(3, 10, 9, 12));
    }

    @Test
    public void testGetMeeting_returnsCorrectMeeting() throws TimeConflictException {
        Meeting m = new Meeting(3, 10, 9, 11);
        m.setDescription("Class");
        room.addMeeting(m);
        assertEquals(m, room.getMeeting(3, 10, 0));
    }

    @Test
    public void testPrintAgenda_day_notNull() {
        assertNotNull(room.printAgenda(3, 10));
    }

    @Test
    public void testPrintAgenda_month_notNull() {
        assertNotNull(room.printAgenda(3));
    }

    @Test
    public void testConflictExceptionMessage_containsRoomID() throws TimeConflictException {
        Meeting m1 = new Meeting(3, 10, 9, 12);
        m1.setDescription("First");
        room.addMeeting(m1);
        try {
            Meeting m2 = new Meeting(3, 10, 10, 14);
            m2.setDescription("Second");
            room.addMeeting(m2);
            fail("Expected TimeConflictException");
        } catch (TimeConflictException e) {
            assertTrue("Exception message should mention room ID LLT6A",
                e.getMessage().contains("LLT6A"));
        }
    }

    // -------------------------------------------------------
    // VALID REJECTIONS - should PASS
    // -------------------------------------------------------

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_conflictRejected() throws TimeConflictException {
        Meeting m1 = new Meeting(3, 10, 9, 12);
        m1.setDescription("First");
        Meeting m2 = new Meeting(3, 10, 10, 14);
        m2.setDescription("Second");
        room.addMeeting(m1);
        room.addMeeting(m2);
    }

    @Test(expected = TimeConflictException.class)
    public void testAddMeeting_invalidMonthRejected() throws TimeConflictException {
        Meeting m = new Meeting(0, 10, 9, 11);
        m.setDescription("X");
        room.addMeeting(m);
    }

    // -------------------------------------------------------
    // BUG: Room.addMeeting for December fails because
    // Calendar.checkTimes uses >= 12 rejecting December
    // This test should PASS but FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug_roomCannotBookDecember() {
        try {
            Meeting m = new Meeting(12, 15, 10, 12);
            m.setDescription("Year end review");
            room.addMeeting(m);
            assertTrue("Room should be busy in December",
                room.isBusy(12, 15, 10, 12));
        } catch (TimeConflictException e) {
            fail("BUG: Cannot book room in December (month 12). " +
                 "Fix: change >= 12 to > 12 in Calendar.checkTimes().");
        }
    }

    // -------------------------------------------------------
    // BUG: getMeeting with invalid month crashes instead
    // of giving a graceful error
    // This test should PASS but FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug_getMeetingInvalidMonthCrashes() {
        try {
            room.getMeeting(99, 1, 0);
            fail("Should have thrown an error for invalid month 99");
        } catch (IndexOutOfBoundsException e) {
            fail("BUG: getMeeting crashed with IndexOutOfBoundsException " +
                 "for invalid month. Fix: add date validation to getMeeting().");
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
            room.removeMeeting(99, 1, 0);
            fail("Should have thrown an error for invalid month 99");
        } catch (IndexOutOfBoundsException e) {
            fail("BUG: removeMeeting crashed with IndexOutOfBoundsException " +
                 "for invalid month. Fix: add date validation to removeMeeting().");
        } catch (Exception e) {
            // graceful error - acceptable
        }
    }
}
