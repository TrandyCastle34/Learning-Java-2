package org.example.writer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class CompanyTotalsWriter {
    public static void write(Map<String, Integer> companyTotalPrices, String filePath) {
        if (companyTotalPrices == null || companyTotalPrices.isEmpty()) {
            throw new IllegalArgumentException("Итоги по компаниям не должны быть null или пустыми.");
        }

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Путь к файлу не должен быть null или пустым.");
        }

        Path path = Path.of(filePath);

        List<String> lines = companyTotalPrices.entrySet().stream()
                .map(entry -> entry.getKey() + " - " + entry.getValue())
                .toList();

        try {
            Files.write(path, lines);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось записать результат в файл: " + filePath + ".", e);
        }
    }
}
