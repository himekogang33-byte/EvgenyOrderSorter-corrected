package ru.teamnightmare.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.teamnightmare.db.Order;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ResultFileWriterTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldCreateFileAndAppendFormattedValues() throws Exception {
        Path file = tempDir.resolve("nested/results.txt");

        ResultFileWriter.append(file, List.of(10, 20), value -> "Значение: " + value);
        ResultFileWriter.append(file, List.of(30), value -> "Значение: " + value);

        assertEquals(List.of("Значение: 10", "Значение: 20", "Значение: 30"),
                Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    @Test
    void shouldWriteOrders() throws Exception {
        Path file = tempDir.resolve("orders.txt");
        Order order = new Order(1L, "ORD-1", "NEW", 1500L, null,
                OffsetDateTime.parse("2026-12-01T10:00:00Z"),
                OffsetDateTime.parse("2026-12-01T10:00:00Z"));

        ResultFileWriter.appendOrders(file, List.of(order));

        assertEquals("ID=1; номер=ORD-1; статус=NEW; сумма=1500 коп.",
                Files.readString(file, StandardCharsets.UTF_8).trim());
    }

    @Test
    void shouldCreateEmptyFileForEmptyCollection() throws Exception {
        Path file = tempDir.resolve("empty.txt");
        ResultFileWriter.append(file, List.of(), Object::toString);
        assertFalse(Files.notExists(file));
        assertEquals(0, Files.size(file));
    }
}
