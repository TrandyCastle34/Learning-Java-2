package org.example.source;

import org.example.model.Order;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public abstract class DelimitedFileOrderSource implements OrderSource {
    private final String separator;

    public DelimitedFileOrderSource(String separator) {
        if (separator == null || separator.isBlank()) {
            throw new IllegalArgumentException("Разделитель не должен быть null или пустым.");
        }

        this.separator = separator;
    }

    @Override
    public List<Order> read(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Путь к файлу с заказами не должен быть null или пустым.");
        }

        List<Order> orders = new ArrayList<>();
        Path path = Path.of(filePath);

        try {
            List<String> lines = Files.readAllLines(path);

            if (lines.isEmpty()) {
                throw new IllegalArgumentException("Файл с заказами не должен быть пустым: " + filePath + ".");
            }

            for (int i = 0; i < lines.size(); i++) {

                int lineNumber = i + 1;

                String[] fields = lines.get(i).split(separator);

                if (fields.length != 3) {
                    throw new IllegalArgumentException("Строка " + lineNumber + ": должно быть 3 поля. Получено: " +
                            fields.length + ".");
                }

                LocalDateTime submittedAt;
                try {
                    submittedAt = LocalDateTime.parse(fields[0]);
                } catch (DateTimeParseException e) {
                    throw new IllegalArgumentException("Строка " + lineNumber + ": дата должна быть в формате " +
                            "2021-02-09T16:00:22. Получено: " + fields[0] + ".", e);
                }

                if (fields[1].isBlank()) {
                    throw new IllegalArgumentException("Строка " + lineNumber +
                            ": название компании не должно быть пустым.");
                }
                String companyName = fields[1].trim();

                int cementQuantityKg;
                try {
                    cementQuantityKg = Integer.parseInt(fields[2]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Строка " + lineNumber +
                            ": количество цемента должно быть целым числом. Получено: " + fields[2] + ".", e);
                }

                if (cementQuantityKg <= 0) {
                    throw new IllegalArgumentException("Строка " + lineNumber +
                            ": количество цемента должно быть больше 0. Получено: " + cementQuantityKg + ".");
                }

                orders.add(new Order(submittedAt, companyName, cementQuantityKg));
            }
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать файл с заказами: " + filePath + ".", e);
        }
        return orders;
    }
}
