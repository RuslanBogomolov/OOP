package ru.nsu.bogomolov;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Хранит плановые контроли и выставленные оценки одного семестра. */
final class Semester {
    private final int number;
    private final List<Assessment> assessments;
    private final Map<Assessment, Grade> grades = new HashMap<>();

    private Semester(int number, List<Assessment> assessments) {
        this.number = number;
        this.assessments = List.copyOf(assessments);
    }

    static Map<Integer, Semester> fromPlan(List<Assessment> plan) {
        Map<Integer, List<Assessment>> assessmentsBySemester = plan.stream()
                .collect(Collectors.groupingBy(Assessment::semester));
        Map<Integer, Semester> semesters = new HashMap<>();
        assessmentsBySemester.forEach((number, assessments) ->
                semesters.put(number, new Semester(number, assessments)));
        return semesters;
    }

    void recordGrade(Assessment assessment, Grade grade, int currentSemester) {
        if (!assessments.contains(assessment)) {
            throw new IllegalArgumentException("Этого контроля нет в учебном плане");
        }
        if (number > currentSemester) {
            throw new IllegalArgumentException("Этот семестр ещё не начался");
        }
        boolean mustBeNumeric = assessment.type() != ControlType.CREDIT;
        if (grade.isNumeric() != mustBeNumeric) {
            throw new IllegalArgumentException("Оценка не подходит этому виду контроля");
        }
        grades.put(assessment, grade);
    }

    IntStream numericGrades() {
        return grades.values().stream()
                .filter(Grade::isNumeric)
                .mapToInt(grade -> grade.points);
    }

    void copyGradesTo(Map<Assessment, Grade> destination) {
        destination.putAll(grades);
    }
}
