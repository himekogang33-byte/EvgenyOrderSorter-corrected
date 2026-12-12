package ru.teamnightmare.io;

import ru.teamnightmare.db.Order;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Function;

/** Записывает результаты в UTF-8, добавляя строки в конец файла. */
public final class ResultFileWriter {
    private ResultFileWriter() {
    }

    /**
     * Добавляет элементы коллекции в файл. Каждый элемент записывается отдельной строкой.
     * Формат строки задаётся переданной функцией.
     */
    public static <T> void append(Path file, Collection<T> values,
                                  Function<? super T, String> formatter) throws IOException {
        Objects.requireNonNull(file, "Путь к файлу не должен быть null");
        Objects.requireNonNull(values, "Коллекция не должна быть null");
        Objects.requireNonNull(formatter, "Форматтер не должен быть null");

        Path absolutePath = file.toAbsolutePath();
        Path parent = absolutePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                absolutePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND)) {
            for (T value : values) {
                writer.write(Objects.requireNonNull(formatter.apply(value),
                        "Форматтер не должен возвращать null"));
                writer.newLine();
            }
        }
    }

    /** Стандартное текстовое представление заказа для файла результатов. */
    public static void appendOrders(Path file, Collection<Order> orders) throws IOException {
        append(file, orders, order -> String.format(
                "ID=%d; номер=%s; статус=%s; сумма=%d коп.",
                order.orderId(), order.orderNumber(), order.statusCode(), order.amountKopecks()));
    }
}
