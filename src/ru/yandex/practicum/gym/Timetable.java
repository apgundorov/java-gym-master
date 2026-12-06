package ru.yandex.practicum.gym;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Timetable {

    private final Map<DayOfWeek, DaySchedule> timetable = new EnumMap<>(DayOfWeek.class);

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek dayOfWeek = trainingSession.getDayOfWeek();
        DaySchedule daySchedule = timetable.computeIfAbsent(dayOfWeek, day -> new DaySchedule());
        daySchedule.add(trainingSession);
    }

    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        DaySchedule daySchedule = timetable.get(dayOfWeek);
        return daySchedule == null ? List.of() : daySchedule.sessionsInOrder;
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        DaySchedule daySchedule = timetable.get(dayOfWeek);
        return daySchedule == null ? List.of() : daySchedule.sessionsByTime.getOrDefault(timeOfDay, List.of());
    }

    public Map<Coach, Integer> getCountByCoaches() {
        Map<Coach, Integer> counts = new LinkedHashMap<>();
        for (DaySchedule daySchedule : timetable.values()) {
            for (TrainingSession session : daySchedule.sessionsInOrder) {
                counts.merge(session.getCoach(), 1, Integer::sum);
            }
        }

        List<Map.Entry<Coach, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort(Map.Entry.<Coach, Integer>comparingByValue().reversed());

        Map<Coach, Integer> sortedCounts = new LinkedHashMap<>();
        for (Map.Entry<Coach, Integer> entry : entries) {
            sortedCounts.put(entry.getKey(), entry.getValue());
        }
        return sortedCounts;
    }

    private static class DaySchedule {
        private final Map<TimeOfDay, List<TrainingSession>> sessionsByTime = new TreeMap<>();
        private List<TrainingSession> sessionsInOrder = List.of();

        private void add(TrainingSession session) {
            TimeOfDay startTime = session.getTimeOfDay();
            List<TrainingSession> sessionsAtStartTime =
                    new ArrayList<>(sessionsByTime.getOrDefault(startTime, List.of()));
            sessionsAtStartTime.add(session);
            sessionsByTime.put(startTime, List.copyOf(sessionsAtStartTime));

            // Обновляем отсортированный список при добавлении, чтобы выдавать его за O(1).
            List<TrainingSession> orderedSessions = new ArrayList<>();
            for (List<TrainingSession> sessions : sessionsByTime.values()) {
                orderedSessions.addAll(sessions);
            }
            sessionsInOrder = List.copyOf(orderedSessions);
        }
    }
}
