package org.example.source;

import org.example.model.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DelimitedFileOrderSourceTest {
    @Test
    public void constructor_shouldNotThrowException_ifSeparatorIsValid() {
        assertDoesNotThrow(() -> new DelimitedFileOrderSource("#") {});
    }

    @Test
    public void constructor_shouldThrowException_ifSeparatorIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new DelimitedFileOrderSource(null) {}
        );

        assertEquals("Разделитель не должен быть null или пустым.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifSeparatorIsEmpty() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new DelimitedFileOrderSource(" ") {}
        );

        assertEquals("Разделитель не должен быть null или пустым.", exception.getMessage());
    }

    @Test
    void read_shouldReadOrders_ifFileIsHashDelimited(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00#Atomic#10",
                "2021-02-09T11:30:00#Pyramid#20"
        ));

        List<Order> expected = List.of(
                new Order(LocalDateTime.of(2021, 2, 9, 10, 0), "Atomic", 10),
                new Order(LocalDateTime.of(2021, 2, 9, 11, 30), "Pyramid", 20)
        );

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        List<Order> result = orderSource.read(file.toString());

        assertEquals(expected, result);
    }

    @Test
    void read_shouldReadOrders_ifFileIsPipeDelimited(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00|Atomic|10",
                "2021-02-09T11:30:00|Pyramid|20"
        ));

        List<Order> expected = List.of(
                new Order(LocalDateTime.of(2021, 2, 9, 10, 0), "Atomic", 10),
                new Order(LocalDateTime.of(2021, 2, 9, 11, 30), "Pyramid", 20)
        );

        OrderSource orderSource = new PipeDelimitedFileOrderSource();
        List<Order> result = orderSource.read(file.toString());

        assertEquals(expected, result);
    }

    @Test
    void read_shouldThrowException_ifFileDoesNotExist(@TempDir Path tempDir) {
        Path file = tempDir.resolve("orders.txt");

        OrderSource orderSource = new PipeDelimitedFileOrderSource();
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Не удалось прочитать файл с заказами: " + file + ".", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifFilePathIsNull() {
        OrderSource orderSource = new HashDelimitedFileOrderSource();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(null)
        );

        assertEquals("Путь к файлу с заказами не должен быть null или пустым.", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifFilePathIsEmpty() {
        OrderSource orderSource = new HashDelimitedFileOrderSource();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read("")
        );

        assertEquals("Путь к файлу с заказами не должен быть null или пустым.", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifFileIsEmpty(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.createFile(file);

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Файл с заказами не должен быть пустым: " + file + ".", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifLineHasFewerThanThreeFields(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00#Atomic#10",
                "2021-02-09T11:30:00#Pyramid"
        ));

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Строка 2: должно быть 3 поля. Получено: 2.", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifLineHasMoreThanThreeFields(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00#Atomic#10",
                "2021-02-09T11:30:00#Pyramid#20#30"
        ));

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Строка 2: должно быть 3 поля. Получено: 4.", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifDateFormatIsInvalid(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00#Atomic#10",
                "202P-02-09T11:30:00#Pyramid#20"
        ));

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Строка 2: дата должна быть в формате 2021-02-09T16:00:22. Получено: 202P-02-09T11:30:00.", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifCompanyNameIsEmpty(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00#Atomic#10",
                "2021-02-09T11:30:00# #20"
        ));

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Строка 2: название компании не должно быть пустым.", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifCementQuantityIsNotInteger(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00#Atomic#10",
                "2021-02-09T11:30:00#Pyramid#20.5"
        ));

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Строка 2: количество цемента должно быть целым числом. Получено: 20.5.", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifCementQuantityIsLessThanZero(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00#Atomic#10",
                "2021-02-09T11:30:00#Pyramid#-1"
        ));

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Строка 2: количество цемента должно быть больше 0. Получено: -1.", exception.getMessage());
    }

    @Test
    void read_shouldThrowException_ifCementQuantityIsZero(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("orders.txt");
        Files.write(file, List.of(
                "2021-02-09T10:00:00#Atomic#10",
                "2021-02-09T11:30:00#Pyramid#0"
        ));

        OrderSource orderSource = new HashDelimitedFileOrderSource();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderSource.read(file.toString())
        );

        assertEquals("Строка 2: количество цемента должно быть больше 0. Получено: 0.", exception.getMessage());
    }
}

