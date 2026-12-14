package ru.nsu.bogomolov;

/** Оценки и отметки, которые можно внести в зачётку. */
public enum Grade {
    /** Неудовлетворительно. */
    FAIL(2),
    /** Удовлетворительно. */
    SATISFACTORY(3),
    /** Хорошо. */
    GOOD(4),
    /** Отлично. */
    EXCELLENT(5),
    /** Зачтено. */
    PASSED(0),
    /** Не зачтено. */
    NOT_PASSED(0);

    final int points;

    Grade(int points) {
        this.points = points;
    }

    boolean isNumeric() {
        return points > 0;
    }
}
