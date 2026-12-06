package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TimetableTest {

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        assertEquals(List.of(singleTrainingSession), timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY));
        assertTrue(timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY).isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        assertEquals(List.of(mondayChildTrainingSession), timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY));
        assertEquals(List.of(thursdayChildTrainingSession, thursdayAdultTrainingSession),
                timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY));
        assertTrue(timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY).isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        assertEquals(List.of(singleTrainingSession),
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0)));
        assertTrue(timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(14, 0)).isEmpty());
    }

    @Test
    void testGetTrainingSessionsWithSameStartTime() {
        Timetable timetable = new Timetable();
        Group children = new Group("Акробатика для детей", Age.CHILD, 60);
        Group adults = new Group("Акробатика для взрослых", Age.ADULT, 90);
        Coach firstCoach = new Coach("Васильев", "Николай", "Сергеевич");
        Coach secondCoach = new Coach("Семёнов", "Виктор", "Кириллович");
        TrainingSession first = new TrainingSession(children, firstCoach, DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession second = new TrainingSession(adults, secondCoach, DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(first);
        timetable.addNewTrainingSession(second);

        assertEquals(List.of(first, second), timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY));
        assertEquals(List.of(first, second),
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0)));
    }

    @Test
    void testGetTrainingSessionsOnDifferentDaysAtTheSameTime() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TimeOfDay startTime = new TimeOfDay(13, 0);
        TrainingSession monday = new TrainingSession(group, coach, DayOfWeek.MONDAY, startTime);
        TrainingSession friday = new TrainingSession(group, coach, DayOfWeek.FRIDAY, startTime);

        timetable.addNewTrainingSession(monday);
        timetable.addNewTrainingSession(friday);

        assertEquals(List.of(monday), timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, startTime));
        assertEquals(List.of(friday), timetable.getTrainingSessionsForDayAndTime(DayOfWeek.FRIDAY, startTime));
        assertTrue(timetable.getTrainingSessionsForDayAndTime(DayOfWeek.TUESDAY, startTime).isEmpty());
    }

    @Test
    void testGetTrainingSessionsOrdersByMinuteWithinSameHour() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession first = new TrainingSession(group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession second = new TrainingSession(group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 30));

        timetable.addNewTrainingSession(second);
        timetable.addNewTrainingSession(first);

        assertEquals(List.of(first, second), timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY));
    }

    @Test
    void testGetCountByCoachesForEmptyTimetable() {
        Timetable timetable = new Timetable();

        assertTrue(timetable.getCountByCoaches().isEmpty());
    }

    @Test
    void testGetCountByCoachesCombinesCoachesWithTheSameFullName() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        Coach sameCoach = new Coach("Васильев", "Николай", "Сергеевич");

        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, sameCoach, DayOfWeek.FRIDAY, new TimeOfDay(13, 0)));

        assertEquals(Map.of(coach, 2), timetable.getCountByCoaches());
    }

    @Test
    void testGetCountByCoachesSortsByDescendingCount() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach firstCoach = new Coach("Васильев", "Николай", "Сергеевич");
        Coach secondCoach = new Coach("Васильев", "Николай", "Петрович");
        Coach thirdCoach = new Coach("Семёнов", "Виктор", "Кириллович");
        TimeOfDay startTime = new TimeOfDay(13, 0);

        timetable.addNewTrainingSession(new TrainingSession(group, thirdCoach, DayOfWeek.MONDAY, startTime));
        timetable.addNewTrainingSession(new TrainingSession(group, secondCoach, DayOfWeek.TUESDAY, startTime));
        timetable.addNewTrainingSession(new TrainingSession(group, firstCoach, DayOfWeek.TUESDAY, startTime));
        timetable.addNewTrainingSession(new TrainingSession(group, firstCoach, DayOfWeek.WEDNESDAY, startTime));
        timetable.addNewTrainingSession(new TrainingSession(group, secondCoach, DayOfWeek.THURSDAY, startTime));
        timetable.addNewTrainingSession(new TrainingSession(group, firstCoach, DayOfWeek.FRIDAY, startTime));

        Map<Coach, Integer> counts = timetable.getCountByCoaches();

        assertEquals(List.of(Map.entry(firstCoach, 3), Map.entry(secondCoach, 2), Map.entry(thirdCoach, 1)),
                new ArrayList<>(counts.entrySet()));
    }
}
