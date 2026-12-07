package ru.nsu.bogomolov.eligibility;

import java.util.List;
import java.util.Map;
import ru.nsu.bogomolov.Assessment;
import ru.nsu.bogomolov.ControlType;
import ru.nsu.bogomolov.Grade;

/** Проверяет успеваемость для повышенной стипендии. */
public final class IncreasedScholarship {
    private static final Map<ControlType, Grade> REQUIRED_SCHOLARSHIP_GRADES = Map.of(
            ControlType.EXAM, Grade.EXCELLENT,
            ControlType.GRADED_CREDIT, Grade.EXCELLENT,
            ControlType.PRACTICE_DEFENSE, Grade.EXCELLENT,
            ControlType.CREDIT, Grade.PASSED
    );

    private IncreasedScholarship() {
    }

    /** Проверяет два предыдущих семестра подряд. */
    public static boolean qualifies(List<Assessment> plan, Map<Assessment, Grade> grades,
            int currentSemester) {
        return isExcellentSession(plan, grades, currentSemester - 1)
                && isExcellentSession(plan, grades, currentSemester - 2);
    }

    private static boolean isExcellentSession(List<Assessment> plan,
            Map<Assessment, Grade> grades, int semester) {
        boolean hasExcellentGrade = false;
        for (Assessment assessment : plan) {
            if (assessment.semester() != semester) {
                continue;
            }
            Grade required = REQUIRED_SCHOLARSHIP_GRADES.get(assessment.type());
            if (required == null) {
                continue;
            }
            if (grades.get(assessment) != required) {
                return false;
            }
            if (required == Grade.EXCELLENT) {
                hasExcellentGrade = true;
            }
        }
        return hasExcellentGrade;
    }
}
