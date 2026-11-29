package ru.nsu.bogomolov;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;

/** Хранит оценки студента и рассчитывает показатели по учебному плану. */
public final class GradeBook {
    /** Основа обучения студента. */
    public enum Funding {
        /** Обучение за счёт бюджета. */
        BUDGET,
        /** Обучение по договору. */
        PAID
    }

    private static final Map<ControlType, Grade> REQUIRED_SCHOLARSHIP_GRADES = Map.of(
            ControlType.EXAM, Grade.EXCELLENT,
            ControlType.GRADED_CREDIT, Grade.EXCELLENT,
            ControlType.PRACTICE_DEFENSE, Grade.EXCELLENT,
            ControlType.CREDIT, Grade.PASSED
    );

    private final Funding funding;
    private final List<Assessment> plan;
    private final Map<Assessment, Grade> grades = new HashMap<>();
    private final DiplomaForecast diploma;
    private int currentSemester;

    /**
     * Создаёт зачётку без выставленных оценок.
     *
     * @param funding основа обучения
     * @param currentSemester текущий семестр, начиная с первого
     * @param plan полный учебный план, включая будущие семестры и ВКР.
     *             Для одной дисциплины в одном семестре итоговым считается
     *             последний экзамен или дифференцированный зачёт в списке
     * @throws IllegalArgumentException если номер семестра меньше единицы
     * @throws NullPointerException если основа обучения, план или его элемент равны {@code null}
     */
    public GradeBook(Funding funding, int currentSemester, List<Assessment> plan) {
        if (currentSemester < 1) {
            throw new IllegalArgumentException("Номер семестра должен быть положительным");
        }
        this.funding = Objects.requireNonNull(funding);
        this.currentSemester = currentSemester;
        this.plan = List.copyOf(plan);
        this.diploma = new DiplomaForecast(this.plan);
    }

    /**
     * Вносит оценку или заменяет ранее внесённую оценку за тот же контроль.
     *
     * @param assessment контроль из учебного плана
     * @param grade результат контроля
     * @throws IllegalArgumentException если контроль отсутствует в плане, относится к будущему
     *         семестру или оценка не подходит этому виду контроля
     * @throws NullPointerException если оценка равна {@code null}
     */
    public void recordGrade(Assessment assessment, Grade grade) {
        Objects.requireNonNull(grade);
        if (!plan.contains(assessment)) {
            throw new IllegalArgumentException("Этого контроля нет в учебном плане");
        }
        if (assessment.semester() > currentSemester) {
            throw new IllegalArgumentException("Этот семестр ещё не начался");
        }
        boolean mustBeNumeric = assessment.type() != ControlType.CREDIT;
        if (grade.isNumeric() != mustBeNumeric) {
            throw new IllegalArgumentException("Оценка не подходит этому виду контроля");
        }
        grades.put(assessment, grade);
    }

    /** Завершает текущий семестр и начинает следующий. */
    public void advanceSemester() {
        currentSemester++;
    }

    /**
     * Считает среднее всех выставленных числовых оценок за всё время обучения.
     *
     * @return средний балл или пустое значение, если числовых оценок пока нет
     */
    public OptionalDouble averageGrade() {
        return grades.values().stream()
                .filter(Grade::isNumeric)
                .mapToInt(grade -> grade.points)
                .average();
    }

    /**
     * Проверяет оценки платного студента за две последние завершённые сессии с экзаменами.
     *
     * @return {@code true}, если таких сессий уже две и все их экзамены сданы на 4 или 5
     */
    public boolean canTransferToBudget() {
        if (funding != Funding.PAID) {
            return false;
        }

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

    /**
     * Проверяет, возможен ли диплом с отличием при наилучших оставшихся оценках.
     *
     * @return {@code true}, если итоговые оценки и защита ВКР ещё позволяют получить диплом
     *         с отличием
     */
    public boolean canGetHonorsDiploma() {
        return diploma.isPossible(grades);
    }

    /**
     * Проверяет условие по успеваемости для повышенной стипендии в текущем семестре.
     *
     * @return {@code true}, если студент учится на бюджете и за два предыдущих семестра подряд
     *         все числовые оценки за сессию равны 5, а обычные зачёты сданы
     */
    public boolean qualifiesForIncreasedScholarship() {
        return funding == Funding.BUDGET
                && isExcellentSession(currentSemester - 1)
                && isExcellentSession(currentSemester - 2);
    }

    private boolean isExcellentSession(int semester) {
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
