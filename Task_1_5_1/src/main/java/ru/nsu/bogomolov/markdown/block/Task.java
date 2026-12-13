package ru.nsu.bogomolov.markdown.block;

import ru.nsu.bogomolov.markdown.Element;

/** Пункт списка задач с отметкой о выполнении. */
public final class Task extends Element {

    /**
     * Создаёт задачу.
     *
     * @param text описание задачи
     * @param done выполнена ли задача
     */
    public Task(String text, boolean done) {
        super((done ? "- [x] " : "- [ ] ") + text);
    }
}
