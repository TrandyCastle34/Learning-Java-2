package org.example.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {
    @Test
    public void constructor_shouldCreateOrder_ifParametersAreValid() {
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "Pyramid", 1);

        assertAll(
                () -> assertEquals(LocalDateTime.of(2021, 2, 9, 16, 0, 22), order.getSubmittedAt()),
                () -> assertEquals("Pyramid", order.getCompanyName()),
                () -> assertEquals(1, order.getCementQuantityKg())
        );
    }

    @Test
    public void constructor_shouldThrowException_ifSubmittedAtIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Order(null, "Pyramid", 1)
        );

        assertEquals("Дата не должна быть null.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifCompanyNameIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), null, 1)
        );

        assertEquals("Название не должно быть null или пустым.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifCompanyNameIsEmpty() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "", 1)
        );

        assertEquals("Название не должно быть null или пустым.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifCementQuantityKgIsZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "Pyramid", 0)
        );

        assertEquals("Количество должно быть больше 0. Получено: 0.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifCementQuantityKgIsLessThanZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "Pyramid", -1)
        );

        assertEquals("Количество должно быть больше 0. Получено: -1.", exception.getMessage());
    }
}