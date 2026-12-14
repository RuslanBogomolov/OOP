package ru.nsu.bogomolov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static ru.nsu.bogomolov.ControlType.ASSIGNMENT;
import static ru.nsu.bogomolov.ControlType.CREDIT;
import static ru.nsu.bogomolov.ControlType.EXAM;
import static ru.nsu.bogomolov.ControlType.GRADED_CREDIT;
import static ru.nsu.bogomolov.ControlType.PRACTICE_DEFENSE;
import static ru.nsu.bogomolov.ControlType.THESIS_DEFENSE;
import static ru.nsu.bogomolov.Grade.EXCELLENT;
import static ru.nsu.bogomolov.Grade.FAIL;
import static ru.nsu.bogomolov.Grade.GOOD;
import static ru.nsu.bogomolov.Grade.NOT_PASSED;
import static ru.nsu.bogomolov.Grade.PASSED;
import static ru.nsu.bogomolov.Grade.SATISFACTORY;
import static ru.nsu.bogomolov.GradeBook.Funding.BUDGET;
import static ru.nsu.bogomolov.GradeBook.Funding.PAID;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GradeBookTest {
    @Test
    void averageUsesAllNumericGradesAndReplacesExistingResults() {
        Assessment earlyExam = new Assessment("Математика", 1, EXAM);
        Assessment finalExam = new Assessment("Математика", 2, EXAM);
        Assessment assignment = new Assessment("Программирование", 2, ASSIGNMENT);
        Assessment anotherAssignment = new Assessment("Программирование", 2, ASSIGNMENT, 2);
        Assessment credit = new Assessment("Физкультура", 2, CREDIT);
        GradeBook book = new GradeBook(PAID, 2,
                List.of(earlyExam, finalExam, assignment, anotherAssignment, credit));

        book.recordGrade(credit, PASSED);
        assertTrue(book.averageGrade().isEmpty());

        book.recordGrade(earlyExam, SATISFACTORY);
        book.recordGrade(finalExam, EXCELLENT);
        book.recordGrade(assignment, GOOD);
        assertEquals(4.0, book.averageGrade().orElseThrow());

        book.recordGrade(assignment, EXCELLENT);
        book.recordGrade(anotherAssignment, GOOD);
        assertEquals(4.25, book.averageGrade().orElseThrow());
    }

    @Test
    void transferUsesTwoCompletedExamSessionsAndIgnoresGradedCredits() {
        Assessment firstExam = new Assessment("Физика", 1, EXAM);
        Assessment secondExam = new Assessment("Математика", 2, EXAM);
        Assessment thirdExam = new Assessment("Программирование", 3, EXAM);
        Assessment anotherExam = new Assessment("Физика", 3, EXAM);
        Assessment gradedCredit = new Assessment("Английский", 3, GRADED_CREDIT);
        List<Assessment> plan = List.of(thirdExam, firstExam, anotherExam, secondExam, gradedCredit);
        GradeBook book = new GradeBook(PAID, 2, plan);
        book.recordGrade(firstExam, SATISFACTORY);
        book.recordGrade(secondExam, GOOD);
        assertFalse(book.canTransferToBudget());

        book.advanceSemester();
        book.recordGrade(thirdExam, EXCELLENT);
        book.recordGrade(anotherExam, EXCELLENT);
        book.recordGrade(gradedCredit, SATISFACTORY);
        assertFalse(book.canTransferToBudget());

        book.advanceSemester();
        assertTrue(book.canTransferToBudget());
        book.advanceSemester();
        assertTrue(book.canTransferToBudget());

        book.recordGrade(anotherExam, FAIL);
        assertFalse(book.canTransferToBudget());
        assertFalse(new GradeBook(BUDGET, 4, plan).canTransferToBudget());
    }

    @Test
    void transferRequiresGradesForBothCompletedSessions() {
        Assessment first = new Assessment("Физика", 1, EXAM);
        Assessment second = new Assessment("Физика", 2, EXAM);
        GradeBook book = new GradeBook(PAID, 3, List.of(first, second));
        book.recordGrade(first, GOOD);
        assertFalse(book.canTransferToBudget());
    }

    @Test
    void scholarshipUsesTwoPreviousConsecutiveSessionsOnBudget() {
        Assessment firstExam = new Assessment("Математика", 1, EXAM);
        Assessment gradedCredit = new Assessment("Английский", 2, GRADED_CREDIT);
        Assessment practice = new Assessment("Практика", 2, PRACTICE_DEFENSE);
        Assessment credit = new Assessment("Физкультура", 2, CREDIT);
        Assessment assignment = new Assessment("Программирование", 2, ASSIGNMENT);
        Assessment currentExam = new Assessment("История", 3, EXAM);
        List<Assessment> plan = List.of(firstExam, gradedCredit, practice, credit, assignment,
                currentExam);
        GradeBook book = new GradeBook(BUDGET, 2, plan);
        book.recordGrade(firstExam, EXCELLENT);
        book.recordGrade(gradedCredit, EXCELLENT);
        book.recordGrade(practice, EXCELLENT);
        book.recordGrade(credit, PASSED);
        book.recordGrade(assignment, SATISFACTORY);
        assertFalse(book.qualifiesForIncreasedScholarship());

        book.advanceSemester();
        book.recordGrade(currentExam, SATISFACTORY);
        assertTrue(book.qualifiesForIncreasedScholarship());

        book.recordGrade(credit, NOT_PASSED);
        assertFalse(book.qualifiesForIncreasedScholarship());
        book.recordGrade(credit, PASSED);
        book.recordGrade(practice, GOOD);
        assertFalse(book.qualifiesForIncreasedScholarship());

        GradeBook paidBook = new GradeBook(PAID, 3, plan);
        paidBook.recordGrade(firstExam, EXCELLENT);
        paidBook.recordGrade(gradedCredit, EXCELLENT);
        paidBook.recordGrade(practice, EXCELLENT);
        paidBook.recordGrade(credit, PASSED);
        assertFalse(paidBook.qualifiesForIncreasedScholarship());
    }

    @Test
    void honorsForecastUsesFinalGradesAndAllowsExactlySeventyFivePercent() {
        Assessment earlyExam = new Assessment("Математика", 1, EXAM);
        Assessment finalExam = new Assessment("Математика", 2, EXAM);
        Assessment sameSemesterCredit = new Assessment("Физика", 1, GRADED_CREDIT);
        Assessment sameSemesterExam = new Assessment("Физика", 1, EXAM);
        Assessment history = new Assessment("История", 2, EXAM);
        Assessment english = new Assessment("Английский", 3, GRADED_CREDIT);
        Assessment thesis = new Assessment("ВКР", 3, THESIS_DEFENSE);
        GradeBook book = new GradeBook(BUDGET, 2,
                List.of(finalExam, earlyExam, sameSemesterCredit, sameSemesterExam, history,
                        english, thesis));

        book.recordGrade(earlyExam, SATISFACTORY);
        book.recordGrade(sameSemesterCredit, SATISFACTORY);
        book.recordGrade(sameSemesterExam, EXCELLENT);
        book.recordGrade(history, GOOD);
        assertTrue(book.canGetHonorsDiploma());

        book.recordGrade(finalExam, GOOD);
        assertFalse(book.canGetHonorsDiploma());
        book.recordGrade(finalExam, EXCELLENT);
        book.advanceSemester();

        book.recordGrade(english, SATISFACTORY);
        assertFalse(book.canGetHonorsDiploma());
        book.recordGrade(english, EXCELLENT);
        book.recordGrade(finalExam, FAIL);
        assertFalse(book.canGetHonorsDiploma());
        book.recordGrade(finalExam, EXCELLENT);

        book.recordGrade(thesis, GOOD);
        assertFalse(book.canGetHonorsDiploma());
        book.recordGrade(thesis, EXCELLENT);
        assertTrue(book.canGetHonorsDiploma());
    }

    @Test
    void honorsForecastRequiresBothThesisAndFinalAssessments() {
        Assessment exam = new Assessment("Математика", 1, EXAM);
        Assessment thesis = new Assessment("ВКР", 8, THESIS_DEFENSE);
        assertFalse(new GradeBook(BUDGET, 1, List.of(exam)).canGetHonorsDiploma());
        assertFalse(new GradeBook(BUDGET, 1, List.of(thesis)).canGetHonorsDiploma());
    }

    @Test
    void validatesSemesterAndGradeInputAndKeepsItsOwnPlan() {
        Assessment exam = new Assessment("Математика", 1, EXAM);
        Assessment credit = new Assessment("Физкультура", 2, CREDIT);
        List<Assessment> plan = new ArrayList<>(List.of(exam, credit));
        GradeBook book = new GradeBook(PAID, 1, plan);
        plan.clear();

        assertThrows(IllegalArgumentException.class, () -> new Assessment("Математика", 0, EXAM));
        assertThrows(IllegalArgumentException.class, () -> new Assessment("Математика", 1, EXAM, 0));
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(PAID, 0, plan));
        assertThrows(IllegalArgumentException.class,
                () -> book.recordGrade(new Assessment("Физика", 1, EXAM), GOOD));
        assertThrows(IllegalArgumentException.class,
                () -> book.recordGrade(new Assessment("Физика", 3, EXAM), GOOD));
        assertThrows(IllegalArgumentException.class, () -> book.recordGrade(credit, PASSED));
        assertThrows(IllegalArgumentException.class, () -> book.recordGrade(exam, PASSED));
        assertThrows(NullPointerException.class, () -> book.recordGrade(exam, null));

        book.recordGrade(exam, GOOD);
        book.advanceSemester();
        assertThrows(IllegalArgumentException.class, () -> book.recordGrade(credit, GOOD));
        book.recordGrade(credit, PASSED);
        assertEquals(4.0, book.averageGrade().orElseThrow());
    }
}
