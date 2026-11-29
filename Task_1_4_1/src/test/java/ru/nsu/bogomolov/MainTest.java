package ru.nsu.bogomolov;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void printsAllFourResults() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            Main.main(new String[0]);
        } finally {
            System.setOut(original);
        }

        assertEquals(List.of(
                "Средний балл: 5.0",
                "Перевод на бюджет: да",
                "Диплом с отличием: да",
                "Повышенная стипендия: нет"
        ), output.toString(StandardCharsets.UTF_8).lines().toList());
    }
}
