package ru.nsu.bogomolov.diploma;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ru.nsu.bogomolov.Assessment;
import ru.nsu.bogomolov.ControlType;
import ru.nsu.bogomolov.Grade;

/** Определяет итоговые контроли по плану и проверяет возможность диплома с отличием. */
public final class DiplomaForecast {
    private static final double REQUIRED_EXCELLENT_SHARE = 0.75;
    private static final Set<ControlType> DIPLOMA_CONTROL_TYPES =
            Set.of(ControlType.EXAM, ControlType.GRADED_CREDIT);

    private final Map<String, Assessment> finalAssessments = new HashMap<>();
    private final List<Assessment> thesisDefenses = new ArrayList<>();

    /** Выбирает итоговые контроли из полного учебного плана. */
    public DiplomaForecast(List<Assessment> plan) {
        for (Assessment assessment : plan) {
            if (assessment.type() == ControlType.THESIS_DEFENSE) {
                thesisDefenses.add(assessment);
            } else if (DIPLOMA_CONTROL_TYPES.contains(assessment.type())) {
                Assessment previous = finalAssessments.get(assessment.subject());
                if (previous == null || assessment.semester() >= previous.semester()) {
                    finalAssessments.put(assessment.subject(), assessment);
                }
            }
        }
    }

    /** Проверяет возможность диплома при наилучших оставшихся оценках. */
    public boolean isPossible(Map<Assessment, Grade> grades) {
        if (thesisDefenses.isEmpty() || finalAssessments.isEmpty()) {
            return false;
        }

        // Для прогноза считаем, что за каждый оставшийся контроль можно получить пятёрку.
        for (Assessment defense : thesisDefenses) {
            if (grades.getOrDefault(defense, Grade.EXCELLENT) != Grade.EXCELLENT) {
                return false;
            }
        }

        int excellent = 0;
        for (Assessment assessment : finalAssessments.values()) {
            Grade grade = grades.getOrDefault(assessment, Grade.EXCELLENT);
            if (grade == Grade.FAIL || grade == Grade.SATISFACTORY) {
                return false;
            }
            if (grade == Grade.EXCELLENT) {
                excellent++;
            }
        }
        return excellent >= finalAssessments.size() * REQUIRED_EXCELLENT_SHARE;
    }
}
