package ru.nsu.bogomolov.markdown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;
import ru.nsu.bogomolov.markdown.block.Table;
import ru.nsu.bogomolov.markdown.inline.Text;

/** Общие правила сравнения элементов Markdown. */
class ElementTest {

    @Test
    void equalElementsHaveEqualHashCodes() {
        Element first = new Text.Bold("Java");
        Element second = new Text.Bold("Java");

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void comparesBothTypeAndContent() {
        Element bold = new Text.Bold("Java");

        assertNotEquals(bold, new Text.Bold("Markdown"));
        assertNotEquals(bold, new Text("**Java**"));
        assertNotEquals(bold, "**Java**");
        assertNotEquals(bold, null);
    }

    @Test
    void comparesTablesByResult() {
        Table first = new Table.Builder().addRow("Номер").addRow(1).build();
        Table second = new Table.Builder().addRow("Номер").addRow("1").build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
