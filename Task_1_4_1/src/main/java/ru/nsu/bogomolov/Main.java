package ru.nsu.bogomolov;

import java.util.List;

/** Показывает работу электронной зачётки на небольшом учебном плане. */
public final class Main {
    private Main() {
    }

    /**
     * Выводит четыре результата для студента на платном обучении.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Assessment math = new Assessment("Математика", 1, ControlType.EXAM);
        Assessment programming = new Assessment("Программирование", 2, ControlType.EXAM);
        Assessment thesis = new Assessment("ВКР", 3, ControlType.THESIS_DEFENSE);
        GradeBook book = new GradeBook(GradeBook.Funding.PAID, 3, List.of(math, programming, thesis));
        book.recordGrade(math, Grade.EXCELLENT);
        book.recordGrade(programming, Grade.EXCELLENT);

        System.out.println("Средний балл: " + book.averageGrade().orElseThrow());
        System.out.println("Перевод на бюджет: " + yesOrNo(book.canTransferToBudget()));
        System.out.println("Диплом с отличием: " + yesOrNo(book.canGetHonorsDiploma()));
        System.out.println("Повышенная стипендия: " + yesOrNo(book.qualifiesForIncreasedScholarship()));
    }

    private static String yesOrNo(boolean value) {
        return value ? "да" : "нет";
    }
}
