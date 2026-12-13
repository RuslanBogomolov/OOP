package ru.nsu.bogomolov.markdown.block;

import java.util.StringJoiner;
import ru.nsu.bogomolov.markdown.Element;

/** Нумерованный или маркированный список. */
public final class MarkdownList extends Element {

    private MarkdownList(String markdown) {
        super(markdown);
    }

    /**
     * Нумерует пункты начиная с единицы.
     *
     * @param items текст или элементы Markdown
     * @return нумерованный список
     */
    public static MarkdownList ordered(Object... items) {
        return build(true, items);
    }

    /**
     * Отмечает каждый пункт дефисом.
     *
     * @param items текст или элементы Markdown
     * @return маркированный список
     */
    public static MarkdownList unordered(Object... items) {
        return build(false, items);
    }

    private static MarkdownList build(boolean ordered, Object[] items) {
        StringJoiner lines = new StringJoiner("\n");
        for (int i = 0; i < items.length; i++) {
            String marker = ordered ? (i + 1) + ". " : "- ";
            String indent = " ".repeat(marker.length());
            lines.add(marker + items[i].toString().replaceAll("\\R", "\n" + indent));
        }
        return new MarkdownList(lines.toString());
    }
}
