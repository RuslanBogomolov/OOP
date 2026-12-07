package ru.nsu.bogomolov.eligibility;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import ru.nsu.bogomolov.Assessment;
import ru.nsu.bogomolov.ControlType;
import ru.nsu.bogomolov.Grade;

/** Проверяет оценки за две последние завершённые сессии с экзаменами. */
public final class BudgetTransfer {
    private BudgetTransfer() {
    }

    /** Проверяет, что в обеих сессиях все экзамены сданы на 4 или 5. */
    public static boolean isPossible(List<Assessment> plan, Map<Assessment, Grade> grades,
            int currentSemester) {
        List<Assessment> completedExams = plan.stream()
                .filter(assessment -> assessment.type() == ControlType.EXAM)
                .filter(assessment -> assessment.semester() < currentSemester)
                .toList();
        List<Integer> lastTwoSessions = completedExams.stream()
                .map(Assessment::semester)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .limit(2)
                .toList();
        return lastTwoSessions.size() == 2 && completedExams.stream()
                .filter(assessment -> lastTwoSessions.contains(assessment.semester()))
                .map(grades::get)
                .allMatch(grade -> grade == Grade.GOOD || grade == Grade.EXCELLENT);
    }
}
