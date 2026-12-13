package ru.nsu.bogomolov.markdown.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.bogomolov.markdown.inline.Text;

/** Проверки построения таблиц. */
class TableTest {

    @Test
    void matchesAssignmentExample() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random")
                .addRow(1, new Text.Bold("8"))
                .addRow(2, 2)
                .addRow(3, 3)
                .addRow(4, new Text.Bold("6"))
                .addRow(5, 3)
                .build();

        assertEquals("""
                | Index | Random |
                | -----:| ------ |
                | 1 | **8** |
                | 2 | 2 |
                | 3 | 3 |
                | 4 | **6** |
                | 5 | 3 |""", table.toString());
    }

    @Test
    void alignsRemainingColumnsToLeft() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_CENTER)
                .addRow("A", "B")
                .build();

        assertEquals("| A | B |\n| :----:| ------ |", table.toString());
    }

    @Test
    void keepsPipesAndLineBreaksInsideCells() {
        Table table = new Table.Builder().addRow("A|B").addRow("1\r\n2").build();
        assertEquals("| A\\|B |\n| ------ |\n| 1<br>2 |", table.toString());
    }

    @Test
    void limitsOnlyDataRowsAndKeepsBuiltTablesIndependent() {
        Table.Builder builder = new Table.Builder().addRow("A").addRow(1).addRow(2);
        Table first = builder.withRowLimit(1).build();
        Table header = builder.withRowLimit(0).build();

        assertEquals("| A |\n| ------ |\n| 1 |", first.toString());
        assertEquals("| A |\n| ------ |", header.toString());
    }

    @Test
    void rejectsNegativeLimit() {
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().withRowLimit(-1));
    }

    @Test
    void requiresHeaderAndMatchingRowWidth() {
        Table.Builder builder = new Table.Builder();
        assertThrows(IllegalStateException.class, builder::build);
        assertThrows(IllegalArgumentException.class, () -> builder.addRow());
        builder.addRow("A", "B");
        assertThrows(IllegalArgumentException.class, () -> builder.addRow(1));
    }
}
