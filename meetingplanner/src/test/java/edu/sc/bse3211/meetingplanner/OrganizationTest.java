package edu.sc.bse3211.meetingplanner;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.util.ArrayList;

public class OrganizationTest {

    private Organization org;

    @Before
    public void setUp() {
        org = new Organization();
    }

    // -------------------------------------------------------
    // NORMAL CASES - should PASS
    // -------------------------------------------------------

    @Test
    public void testEmployeeCount() {
        assertEquals(5, org.getEmployees().size());
    }

    @Test
    public void testRoomCount() {
        assertEquals(5, org.getRooms().size());
    }

    @Test
    public void testGetRoom_validID() throws Exception {
        Room r = org.getRoom("LLT6A");
        assertEquals("LLT6A", r.getID());
    }

    @Test
    public void testGetEmployee_validName() throws Exception {
        Person p = org.getEmployee("Shema Collins");
        assertEquals("Shema Collins", p.getName());
    }

    @Test
    public void testGetEmployees_containsAllNames() {
        ArrayList<Person> employees = org.getEmployees();
        String[] expected = {"Namugga Martha", "Shema Collins",
                             "Acan Brenda", "Kazibwe Julius", "Kukunda Lynn"};
        for (String name : expected) {
            boolean found = false;
            for (Person p : employees) {
                if (p.getName().equals(name)) found = true;
            }
            assertTrue(name + " should be in employee list", found);
        }
    }

    @Test
    public void testGetRooms_containsAllRooms() {
        ArrayList<Room> rooms = org.getRooms();
        String[] expected = {"LLT6A", "LLT6B", "LLT3A", "LLT2C", "LAB2"};
        for (String id : expected) {
            boolean found = false;
            for (Room r : rooms) {
                if (r.getID().equals(id)) found = true;
            }
            assertTrue(id + " should be in rooms list", found);
        }
    }

    // -------------------------------------------------------
    // VALID REJECTIONS - should PASS
    // -------------------------------------------------------

    @Test(expected = Exception.class)
    public void testGetRoom_invalidIDRejected() throws Exception {
        org.getRoom("DOESNOTEXIST");
    }

    @Test(expected = Exception.class)
    public void testGetEmployee_invalidNameRejected() throws Exception {
        org.getEmployee("Ghost Person");
    }

    // -------------------------------------------------------
    // INTEGRATION - Book meeting through org objects
    // should PASS
    // -------------------------------------------------------

    @Test
    public void testBookMeeting_roomAndPersonBothUpdated() throws Exception {
        Room room = org.getRoom("LLT6A");
        Person person = org.getEmployee("Shema Collins");
        ArrayList<Person> attendees = new ArrayList<>();
        attendees.add(person);

        Meeting meeting = new Meeting(8, 14, 10, 12, attendees, room, "Design review");
        room.addMeeting(meeting);
        person.addMeeting(meeting);

        assertTrue(room.isBusy(8, 14, 10, 12));
        assertTrue(person.isBusy(8, 14, 10, 12));
    }

    @Test
    public void testCancelMeeting_roomAndPersonBothFree() throws Exception {
        Room room = org.getRoom("LLT6A");
        Person person = org.getEmployee("Shema Collins");
        ArrayList<Person> attendees = new ArrayList<>();
        attendees.add(person);

        Meeting meeting = new Meeting(8, 15, 10, 12, attendees, room, "Planning");
        room.addMeeting(meeting);
        person.addMeeting(meeting);

        room.removeMeeting(8, 15, 0);
        person.removeMeeting(8, 15, 0);

        assertFalse(room.isBusy(8, 15, 10, 12));
        assertFalse(person.isBusy(8, 15, 10, 12));
    }

    // -------------------------------------------------------
    // BUG: Cannot book any meeting in December because
    // Calendar.checkTimes rejects month 12
    // This test should PASS but FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug_cannotBookMeetingInDecember() throws Exception {
        Room room = org.getRoom("LLT6A");
        Person person = org.getEmployee("Shema Collins");
        ArrayList<Person> attendees = new ArrayList<>();
        attendees.add(person);

        Meeting meeting = new Meeting(12, 15, 10, 12, attendees, room, "Year end");
        try {
            room.addMeeting(meeting);
            person.addMeeting(meeting);
            assertTrue(room.isBusy(12, 15, 10, 12));
            assertTrue(person.isBusy(12, 15, 10, 12));
        } catch (TimeConflictException e) {
            fail("BUG: Cannot book meeting in December (month 12). " +
                 "Fix: change >= 12 to > 12 in Calendar.checkTimes().");
        }
    }

    // -------------------------------------------------------
    // BUG: Two employees can be double-booked if they are
    // added to the same meeting - only the meeting object
    // is shared, not independently validated per person
    // This test should PASS but FAILS - exposing the bug
    // -------------------------------------------------------

    @Test
    public void testBug_twoEmployeesDoubleBooked() throws Exception {
        Room room = org.getRoom("LLT6A");
        Person person1 = org.getEmployee("Shema Collins");
        Person person2 = org.getEmployee("Acan Brenda");

        // Book person1 first
        Meeting first = new Meeting(8, 20, 10, 12);
        first.setDescription("First meeting");
        person1.addMeeting(first);

        // Now try to book person1 again at same time in a different meeting
        ArrayList<Person> attendees = new ArrayList<>();
        attendees.add(person1);
        attendees.add(person2);
        Meeting second = new Meeting(8, 20, 10, 12, attendees, room, "Second meeting");

        try {
            // person1 should be rejected - already busy
            person1.addMeeting(second);
            fail("BUG: Person1 was double-booked at the same time slot.");
        } catch (TimeConflictException e) {
            // Correct - person1 is already busy, should be rejected
            assertTrue(e.getMessage().contains("Shema Collins"));
        }
    }
}
