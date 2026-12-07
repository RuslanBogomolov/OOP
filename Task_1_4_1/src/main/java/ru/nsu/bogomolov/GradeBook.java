package ru.nsu.bogomolov;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import ru.nsu.bogomolov.diploma.DiplomaForecast;
import ru.nsu.bogomolov.eligibility.BudgetTransfer;
import ru.nsu.bogomolov.eligibility.IncreasedScholarship;

/** Хранит оценки студента и рассчитывает показатели по учебному плану. */
public final class GradeBook {
    /** Основа обучения студента. */
    public enum Funding {
        /** Обучение за счёт бюджета. */
        BUDGET,
        /** Обучение по договору. */
        PAID
    }

    private final Funding funding;
    private final List<Assessment> plan;
    private final Map<Integer, Semester> semesters;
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
        this.semesters = Semester.fromPlan(this.plan);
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
        Semester semester = semesters.get(Objects.requireNonNull(assessment).semester());
        if (semester == null) {
            throw new IllegalArgumentException("Этого контроля нет в учебном плане");
        }
        semester.recordGrade(assessment, grade, currentSemester);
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
        return semesters.values().stream()
                .flatMapToInt(Semester::numericGrades)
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

        return BudgetTransfer.isPossible(plan, recordedGrades(), currentSemester);
    }

    /**
     * Проверяет, возможен ли диплом с отличием при наилучших оставшихся оценках.
     *
     * @return {@code true}, если итоговые оценки и защита ВКР ещё позволяют получить диплом
     *         с отличием
     */
    public boolean canGetHonorsDiploma() {
        return diploma.isPossible(recordedGrades());
    }

    /**
     * Проверяет условие по успеваемости для повышенной стипендии в текущем семестре.
     *
     * @return {@code true}, если студент учится на бюджете и за два предыдущих семестра подряд
     *         все числовые оценки за сессию равны 5, а обычные зачёты сданы
     */
    public boolean qualifiesForIncreasedScholarship() {
        return funding == Funding.BUDGET
                && IncreasedScholarship.qualifies(plan, recordedGrades(), currentSemester);
    }

    private Map<Assessment, Grade> recordedGrades() {
        Map<Assessment, Grade> grades = new HashMap<>();
        for (Semester semester : semesters.values()) {
            semester.copyGradesTo(grades);
        }
        return grades;
    }
}
