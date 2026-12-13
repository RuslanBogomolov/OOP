package ru.nsu.bogomolov.markdown;

import java.util.Objects;

/** Неизменяемый элемент Markdown. Равенство определяется типом элемента и его разметкой. */
public abstract class Element {
    private final String markdown;

    /**
     * Сохраняет готовую разметку элемента.
     *
     * @param markdown строка в формате Markdown
     */
    protected Element(String markdown) {
        this.markdown = Objects.requireNonNull(markdown);
    }

    /** Возвращает разметку без дополнительного перевода строки. */
    @Override
    public final String toString() {
        return markdown;
    }

    /** Сравнивает тип и разметку двух элементов. */
    @Override
    public final boolean equals(Object other) {
        return other instanceof Element element
                && getClass() == element.getClass()
                && markdown.equals(element.markdown);
    }

    /** Учитывает те же данные, что и метод сравнения. */
    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), markdown);
    }
}
