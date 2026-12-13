package ru.nsu.bogomolov.markdown.block;

import ru.nsu.bogomolov.markdown.Element;

/** Блок кода с необязательным указанием языка. */
public final class CodeBlock extends Element {

    /**
     * Создаёт блок без подсветки синтаксиса.
     *
     * @param code исходный код
     */
    public CodeBlock(String code) {
        this("", code);
    }

    /**
     * Создаёт блок с указанием языка для подсветки.
     *
     * @param language название языка
     * @param code исходный код
     */
    public CodeBlock(String language, String code) {
        super(format(language, code));
    }

    private static String format(String language, String code) {
        String fence = "```";
        while (code.contains(fence)) {
            fence += "`";
        }
        String end = code.endsWith("\n") ? "" : "\n";
        return fence + language + "\n" + code + end + fence;
    }
}
