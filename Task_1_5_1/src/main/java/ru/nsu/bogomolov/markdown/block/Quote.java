package ru.nsu.bogomolov.markdown.block;

import ru.nsu.bogomolov.markdown.Element;

/** Цитата из одной или нескольких строк. */
public final class Quote extends Element {

    /**
     * Отмечает каждую строку знаком цитаты.
     *
     * @param text текст цитаты
     */
    public Quote(String text) {
        super("> " + text.replaceAll("\\R", "\n> "));
    }
}
