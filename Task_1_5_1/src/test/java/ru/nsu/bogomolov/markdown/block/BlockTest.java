package ru.nsu.bogomolov.markdown.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.bogomolov.markdown.inline.Text;

/** Проверки блочных элементов Markdown. */
class BlockTest {

    @Test
    void createsHeadingsFromOneToSix() {
        assertEquals("# Глава", new Heading(1, "Глава").toString());
        assertEquals("###### Пункт", new Heading(6, "Пункт").toString());
        assertThrows(IllegalArgumentException.class, () -> new Heading(0, "Глава"));
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, "Пункт"));
    }

    @Test
    void quotesEveryLine() {
        Quote quote = new Quote("Первая\r\nВторая\n\nТретья");
        assertEquals("> Первая\n> Вторая\n> \n> Третья", quote.toString());
    }

    @Test
    void marksCompletedTasks() {
        assertEquals("- [x] Написать код", new Task("Написать код", true).toString());
        assertEquals("- [ ] Запустить", new Task("Запустить", false).toString());
    }

    @Test
    void preservesCodeAndLineBreaks() {
        CodeBlock block = new CodeBlock("java", "int x = 1;\nx++;");
        assertEquals("```java\nint x = 1;\nx++;\n```", block.toString());
        assertEquals("```\nx\n```", new CodeBlock("x\n").toString());
        assertEquals("````\n```\n````", new CodeBlock("```").toString());
    }

    @Test
    void numbersItemsAndIndentsContinuationLines() {
        MarkdownList list = MarkdownList.ordered("Один\nпродолжение", new Text.Bold("Два"));
        assertEquals("1. Один\n   продолжение\n2. **Два**", list.toString());
    }

    @Test
    void createsBulletList() {
        MarkdownList list = MarkdownList.unordered("Один", new Text.Italic("Два"));
        assertEquals("- Один\n- *Два*", list.toString());
        assertEquals("", MarkdownList.unordered().toString());
    }
}
