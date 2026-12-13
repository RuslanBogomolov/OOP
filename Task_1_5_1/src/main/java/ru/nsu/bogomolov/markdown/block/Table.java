package ru.nsu.bogomolov.markdown.block;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import ru.nsu.bogomolov.markdown.Element;

/** Таблица Markdown с заголовком и выравниванием по столбцам. */
public final class Table extends Element {
    /** Выравнивание по левому краю, принятое по умолчанию. */
    public static final String ALIGN_LEFT = "------ ";
    /** Выравнивание по центру. */
    public static final String ALIGN_CENTER = ":----:";
    /** Выравнивание по правому краю. */
    public static final String ALIGN_RIGHT = "-----:";

    private Table(String markdown) {
        super(markdown);
    }

    /** Собирает таблицу по строкам. Первая строка становится заголовком. */
    public static final class Builder {
        private final List<String> rows = new ArrayList<>();
        private List<String> alignments = List.of();
        private int columns;
        private int rowLimit = Integer.MAX_VALUE;

        /** Создаёт пустую таблицу без ограничения числа строк. */
        public Builder() {
        }

        /**
         * Задаёт выравнивание столбцов слева направо.
         * Для остальных столбцов используется левый край.
         *
         * @param alignments значения ALIGN_LEFT, ALIGN_CENTER или ALIGN_RIGHT
         * @return текущий построитель
         */
        public Builder withAlignments(String... alignments) {
            this.alignments = List.of(alignments);
            return this;
        }

        /**
         * Ограничивает число выводимых строк данных без учёта заголовка.
         *
         * @param limit максимальное число строк
         * @return текущий построитель
         * @throws IllegalArgumentException если ограничение отрицательное
         */
        public Builder withRowLimit(int limit) {
            if (limit < 0) {
                throw new IllegalArgumentException("Число строк не может быть отрицательным");
            }
            rowLimit = limit;
            return this;
        }

        /**
         * Добавляет строку той же ширины, что и заголовок.
         *
         * @param cells содержимое ячеек, например строки, числа или элементы Markdown
         * @return текущий построитель
         * @throws IllegalArgumentException если строка пуста или число ячеек не совпадает
         */
        public Builder addRow(Object... cells) {
            if (rows.isEmpty()) {
                columns = cells.length;
            }
            if (cells.length == 0 || cells.length != columns) {
                throw new IllegalArgumentException("Проверьте число ячеек в строке");
            }

            StringJoiner row = new StringJoiner(" | ", "| ", " |");
            for (Object cell : cells) {
                row.add(cell.toString().replace("|", "\\|").replaceAll("\\R", "<br>"));
            }
            rows.add(row.toString());
            return this;
        }

        /**
         * Собирает таблицу с текущими настройками.
         *
         * @return готовая таблица
         * @throws IllegalStateException если не добавлен заголовок
         */
        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException("Добавьте заголовок таблицы");
            }

            StringJoiner table = new StringJoiner("\n");
            table.add(rows.get(0));
            table.add(separator());
            for (int i = 1; i < rows.size() && i <= rowLimit; i++) {
                table.add(rows.get(i));
            }
            return new Table(table.toString());
        }

        private String separator() {
            StringJoiner line = new StringJoiner("| ", "| ", "|");
            for (int i = 0; i < columns; i++) {
                line.add(i < alignments.size() ? alignments.get(i) : ALIGN_LEFT);
            }
            return line.toString();
        }
    }
}
