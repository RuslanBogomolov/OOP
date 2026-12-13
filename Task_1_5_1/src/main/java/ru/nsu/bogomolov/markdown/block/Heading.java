package ru.nsu.bogomolov.markdown.block;

import ru.nsu.bogomolov.markdown.Element;

/** Заголовок одного из шести уровней Markdown. */
public final class Heading extends Element {

    /**
     * Создаёт заголовок с заданным числом решёток.
     *
     * @param level уровень от 1 до 6
     * @param text текст заголовка
     * @throws IllegalArgumentException если уровень выходит за пределы диапазона
     */
    public Heading(int level, String text) {
        super(prefix(level) + " " + text);
    }

    private static String prefix(int level) {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("Уровень заголовка должен быть от 1 до 6");
        }
        return "#".repeat(level);
    }
}
