package org.example.writer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CompanyTotalsWriterTest {
    @Test
    public void write_shouldWriteTotalsToFile_ifTotalsAreValid(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");

        Map<String, Integer> companyTotalPrices = Map.of("Atomic", 350);
        CompanyTotalsWriter.write(companyTotalPrices, file.toString());

        assertEquals(List.of("Atomic - 350"), Files.readAllLines(file));
    }

    @Test
    public void write_shouldThrowException_ifDirectoryDoesNotExist(@TempDir Path tempDir) {
        Path path = tempDir.resolve("wrongData").resolve("result.txt");

        Map<String, Integer> companyTotalPrices = Map.of("Atomic", 350);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> CompanyTotalsWriter.write(companyTotalPrices, path.toString())
        );

        assertEquals("Не удалось записать результат в файл: " + path + ".", exception.getMessage());
    }

    @Test
    public void write_shouldThrowException_ifCompanyTotalPricesIsNull(@TempDir Path tempDir) {
        Path path = tempDir.resolve("wrongData").resolve("result.txt");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> CompanyTotalsWriter.write(null, path.toString())
        );

        assertEquals("Итоги по компаниям не должны быть null или пустыми.", exception.getMessage());
    }

    @Test
    public void write_shouldThrowException_ifCompanyTotalPricesIsEmpty(@TempDir Path tempDir) {
        Path path = tempDir.resolve("wrongData").resolve("result.txt");

        Map<String, Integer> companyTotalPrices = Map.of();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> CompanyTotalsWriter.write(companyTotalPrices, path.toString())
        );

        assertEquals("Итоги по компаниям не должны быть null или пустыми.", exception.getMessage());
    }

    @Test
    public void write_shouldThrowException_ifFilePathIsNull() {
        Map<String, Integer> companyTotalPrices = Map.of("Atomic", 350);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> CompanyTotalsWriter.write(companyTotalPrices, null)
        );

        assertEquals("Путь к файлу не должен быть null или пустым.", exception.getMessage());
    }

    @Test
    public void write_shouldThrowException_ifFilePathIsEmpty() {
        Map<String, Integer> companyTotalPrices = Map.of("Atomic", 350);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> CompanyTotalsWriter.write(companyTotalPrices, " ")
        );

        assertEquals("Путь к файлу не должен быть null или пустым.", exception.getMessage());
    }
}
