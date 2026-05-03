package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;
import org.junit.Test;

public class MeetingTest {

    // -------------------------------------------------------
    // NORMAL CASES - should PASS
    // -------------------------------------------------------

    @Test
    public void testDefaultConstructor() {
        Meeting m = new Meeting();
        assertNotNull(m);
    }

    @Test
    public void testTwoArgConstructor_setsMonthDay() {
        Meeting m = new Meeting(4, 20);
        assertEquals(4, m.getMonth());
        assertEquals(20, m.getDay());
        assertEquals(0, m.getStartTime());
        assertEquals(23, m.getEndTime());
    }

    @Test
    public void testThreeArgConstructor_setsDescription() {
        Meeting m = new Meeting(4, 20, "Team standup");
        assertEquals("Team standup", m.getDescription());
        assertEquals(0, m.getStartTime());
        assertEquals(23, m.getEndTime());
    }

    @Test
    public void testFourArgConstructor_setsAllFields() {
        Meeting m = new Meeting(7, 14, 10, 15);
        assertEquals(7, m.getMonth());
        assertEquals(14, m.getDay());
        assertEquals(10, m.getStartTime());
        assertEquals(15, m.getEndTime());
    }

    @Test
    public void testSetters_updateAllFields() {
        Meeting m = new Meeting();
        m.setMonth(8);
        m.setDay(22);
        m.setStartTime(9);
        m.setEndTime(11);
        m.setDescription("Sprint review");
        assertEquals(8, m.getMonth());
        assertEquals(22, m.getDay());
        assertEquals(9, m.getStartTime());
        assertEquals(11, m.getEndTime());
        assertEquals("Sprint review", m.getDescription());
    }

    @Test
    public void testSetRoom() {
        Meeting m = new Meeting();
        Room r = new Room("LLT6A");
        m.setRoom(r);
        assertEquals(r, m.getRoom());
    }

    // -------------------------------------------------------
    // BUG: Meeting(month,day,start,end) leaves description,
    // room and attendees as null.
    // toString() then crashes with NPE.
    // This test should PASS but FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug_toStringCrashesWithNullRoomAndAttendees() {
        Meeting m = new Meeting(3, 15, 9, 11);
        m.setDescription("Test meeting");
        // room and attendees are still null
        try {
            String s = m.toString();
            assertNotNull("toString should return a string", s);
        } catch (NullPointerException e) {
            fail("BUG: Meeting.toString() crashed with NPE because room " +
                 "and attendees are null. " +
                 "Fix: add null checks in toString() or initialize " +
                 "attendees list and room in all constructors.");
        }
    }

    @Test
    public void testBug_addAttendeeWithNullListCrashes() {
        Meeting m = new Meeting(3, 15, 9, 11);
        m.setDescription("Test");
        Person p = new Person("Test Person");
        try {
            m.addAttendee(p);
            assertTrue(m.getAttendees().contains(p));
        } catch (NullPointerException e) {
            fail("BUG: addAttendee() crashed with NPE because attendees " +
                 "list is never initialized in Meeting(m,d,s,e) constructor. " +
                 "Fix: initialize attendees = new ArrayList<>() in all constructors.");
        }
    }
}
