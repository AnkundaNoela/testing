# BSE3211 – Meeting Planner: Unit Test Plan

## 1. Overview

This test plan covers unit testing of the Meeting Planner application.
Tests are written in JUnit 4 and target all 5 classes: Calendar, Meeting, Room, Person, Organization.

---

## 2. What We Are Testing

| Feature                     | Class(es)                    |
| --------------------------- | ---------------------------- |
| Add a meeting               | Calendar, Room, Person       |
| Detect scheduling conflicts | Calendar, Room, Person       |
| Check availability          | Calendar.isBusy()            |
| Remove / clear meetings     | Calendar, Room, Person       |
| Print agenda (day & month)  | Calendar, Room, Person       |
| Validate dates and times    | Calendar.checkTimes()        |
| Manage employees and rooms  | Organization                 |
| Meeting data integrity      | Meeting constructors/getters |

---

## 3. Test Cases

### 3.1 Normal Cases (should PASS)

| Test                                    | What it checks                     |
| --------------------------------------- | ---------------------------------- |
| Add a valid holiday meeting             | Meeting added, calendar shows busy |
| Add two non-overlapping meetings        | Both stored correctly              |
| isBusy returns false on empty day       | No false positives                 |
| isBusy returns true after meeting added | Meeting is detected                |
| Remove meeting clears the slot          | Slot becomes free                  |
| printAgenda returns correct string      | Output contains correct date       |
| January 31 accepted                     | 31-day month boundary works        |
| March 31 accepted                       | 31-day month boundary works        |
| October 31 accepted                     | 31-day month boundary works        |
| June 30 accepted                        | 30-day month last valid day works  |
| September 30 accepted                   | 30-day month last valid day works  |
| February 28 accepted                    | Last valid day of Feb 2026 works   |
| Midnight meeting 0-1 accepted           | Lower hour boundary works          |
| End of day meeting 22-23 accepted       | Upper hour boundary works          |

### 3.2 Invalid Input Cases (should throw TimeConflictException)

| Test                     | Invalid Input   | Expected              |
| ------------------------ | --------------- | --------------------- |
| Month = 0                | month=0         | TimeConflictException |
| Day = 0                  | day=0           | TimeConflictException |
| Day = 32                 | day=32          | TimeConflictException |
| Start after end          | start=14, end=9 | TimeConflictException |
| Negative hour            | start=-1        | TimeConflictException |
| Hour > 23                | end=24          | TimeConflictException |
| Two overlapping meetings | Same time slot  | TimeConflictException |

### 3.3 Bug-Exposing Tests (FAIL on purpose — real bugs)

| Test                                             | Bug                             | Fix                                  |
| ------------------------------------------------ | ------------------------------- | ------------------------------------ |
| testBug1_decemberShouldBeAccepted                | December rejected               | >= 12 should be > 12                 |
| testBug2_feb29ShouldBeRejected                   | Feb 29 accepted (not leap year) | Fix description skip in addMeeting() |
| testBug3_apr31ShouldBeRejected                   | April 31 accepted               | Fix description skip                 |
| testBug_june31ShouldBeRejected                   | June 31 accepted                | Fix description skip                 |
| testBug_september31ShouldBeRejected              | September 31 accepted           | Fix description skip                 |
| testBug_feb30ShouldBeRejected                    | Feb 30 accepted                 | Fix description skip                 |
| testBug_feb31ShouldBeRejected                    | Feb 31 accepted                 | Fix description skip                 |
| testBug_december31ShouldBeAccepted               | Dec 31 rejected                 | Fix >= 12 bug                        |
| testBug4_getMeetingInvalidMonthShouldNotCrash    | getMeeting crashes              | Add validation                       |
| testBug5_removeMeetingInvalidMonthShouldNotCrash | removeMeeting crashes           | Add validation                       |
| testBug6_sameHourMeetingShouldBeAccepted         | Same-hour rejected              | >= mEnd should be > mEnd             |
| testBug7_meetingToStringShouldNotCrash           | toString() NPE                  | Null checks needed                   |
| testBug_toStringCrashesWithNullRoomAndAttendees  | toString() NPE                  | Initialize fields                    |
| testBug_addAttendeeWithNullListCrashes           | addAttendee() NPE               | Initialize attendees list            |

---

## 4. Results Summary

| File             | Total | Pass | Fail |
| ---------------- | ----- | ---- | ---- |
| CalendarTest     | 39    | 26   | 13   |
| MeetingTest      | 8     | 6    | 2    |
| RoomTest         | 15    | 12   | 3    |
| PersonTest       | 15    | 12   | 3    |
| OrganizationTest | 12    | 11   | 1    |
| TOTAL            | 89    | 67   | 22   |

---

## 5. Bugs Found

**Bug 1 — December rejected**
Location: Calendar.checkTimes() — condition mMonth >= 12 wrongly rejects month 12
Fix: change >= 12 to > 12

**Bug 2 — Non-existent days can be booked**
Location: Calendar.addMeeting() — skips pre-blocked days with description "Day does not exist"
Affected: Feb 29/30/31, Apr 31, Jun 31, Sep 31, Nov 31
Fix: remove or rework the description skip logic

**Bug 3 — getMeeting and removeMeeting crash**
Location: Calendar.getMeeting() and removeMeeting() — no input validation
Fix: add checkTimes() call before accessing the list

**Bug 4 — Same-hour meetings rejected**
Location: Calendar.checkTimes() — condition mStart >= mEnd
Fix: change >= to >

**Bug 5 — Meeting fields left null**
Location: Meeting(int,int,int,int) constructor — description, room, attendees never initialized
Fix: initialize all fields in every constructor

---

## 6. Running the Tests

Run all tests:
mvn clean test

Run one file:
mvn test -Dtest=CalendarTest

Run one test:
mvn test -Dtest=CalendarTest#testBug1_decemberShouldBeAccepted
