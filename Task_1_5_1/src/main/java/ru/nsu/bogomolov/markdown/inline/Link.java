package ru.nsu.bogomolov.markdown.inline;

import ru.nsu.bogomolov.markdown.Element;

/** Гиперссылка с подписью. */
public final class Link extends Element {

    /**
     * Создаёт ссылку.
     *
     * @param label видимый текст
     * @param url адрес страницы
     */
    public Link(String label, String url) {
        super("[" + label + "](" + url + ")");
    }
}
