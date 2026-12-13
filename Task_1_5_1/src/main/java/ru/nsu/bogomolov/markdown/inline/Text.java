package ru.nsu.bogomolov.markdown.inline;

import ru.nsu.bogomolov.markdown.Element;

/** Простой текст и варианты его оформления в Markdown. */
public class Text extends Element {

    /**
     * Оставляет текст без изменений.
     *
     * @param text исходная строка
     */
    public Text(String text) {
        super(text);
    }

    /** Полужирный текст. */
    public static final class Bold extends Text {

        /**
         * Выделяет текст полужирным.
         *
         * @param text исходная строка
         */
        public Bold(String text) {
            super("**" + text + "**");
        }
    }

    /** Курсив. */
    public static final class Italic extends Text {

        /**
         * Выделяет текст курсивом.
         *
         * @param text исходная строка
         */
        public Italic(String text) {
            super("*" + text + "*");
        }
    }

    /** Зачёркнутый текст. */
    public static final class Strikethrough extends Text {

        /**
         * Зачёркивает текст.
         *
         * @param text исходная строка
         */
        public Strikethrough(String text) {
            super("~~" + text + "~~");
        }
    }

    /** Однострочный фрагмент кода. */
    public static final class Code extends Text {

        /**
         * Обрамляет код обратными кавычками.
         *
         * @param code строка кода
         */
        public Code(String code) {
            super(format(code));
        }

        private static String format(String code) {
            String fence = "`";
            while (code.contains(fence)) {
                fence += "`";
            }
            if (code.startsWith("`") || code.endsWith("`")) {
                return fence + " " + code + " " + fence;
            }
            return fence + code + fence;
        }
    }
}
