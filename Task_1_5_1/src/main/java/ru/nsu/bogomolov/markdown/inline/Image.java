package ru.nsu.bogomolov.markdown.inline;

import ru.nsu.bogomolov.markdown.Element;

/** Изображение с альтернативным текстом. */
public final class Image extends Element {

    /**
     * Вставляет изображение по адресу или пути к файлу.
     *
     * @param alt описание изображения
     * @param url адрес изображения
     */
    public Image(String alt, String url) {
        super("![" + alt + "](" + url + ")");
    }
}
