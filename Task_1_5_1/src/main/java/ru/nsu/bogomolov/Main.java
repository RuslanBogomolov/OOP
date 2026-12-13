package ru.nsu.bogomolov;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import ru.nsu.bogomolov.markdown.block.CodeBlock;
import ru.nsu.bogomolov.markdown.block.Heading;
import ru.nsu.bogomolov.markdown.block.MarkdownList;
import ru.nsu.bogomolov.markdown.block.Quote;
import ru.nsu.bogomolov.markdown.block.Table;
import ru.nsu.bogomolov.markdown.block.Task;
import ru.nsu.bogomolov.markdown.inline.Image;
import ru.nsu.bogomolov.markdown.inline.Link;
import ru.nsu.bogomolov.markdown.inline.Text;

/** Пример генерации отчёта в формате Markdown. */
public final class Main {

    private Main() {
    }

    /**
     * Записывает пример из задания в файл report.md в кодировке UTF-8.
     *
     * @param args аргументы не используются
     * @throws IOException если отчёт не удалось записать
     */
    public static void main(String[] args) throws IOException {
        Table.Builder table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random");

        for (int i = 1; i <= 5; i++) {
            int value = (int) (Math.random() * 10);
            table.addRow(i, value > 5 ? new Text.Bold(String.valueOf(value)) : value);
        }

        String tasks = String.join("\n",
                new Task("Собрать данные", true).toString(),
                new Task("Построить график", false).toString());

        String report = String.join("\n\n",
                new Heading(1, "Результаты эксперимента").toString(),
                new Quote("Значения больше пяти выделены полужирным.").toString(),
                table.build().toString(),
                new Heading(2, "Как повторить эксперимент").toString(),
                MarkdownList.ordered("Получить число", "Добавить его в таблицу").toString(),
                new CodeBlock("java", "int value = (int) (Math.random() * 10);").toString(),
                tasks,
                new Link("Описание эксперимента", "src/main/java/ru/nsu/bogomolov/Main.java").toString(),
                new Image("График значений", "test/images.png").toString());
        Files.writeString(Path.of("report.md"), report + "\n");
    }
}
