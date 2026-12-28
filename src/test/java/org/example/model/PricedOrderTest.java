package org.example.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class PricedOrderTest {
    @Test
    public void constructor_shouldCreatePricedOrder_ifParametersAreValid() {
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "Pyramid", 1);
        PricedOrder pricedOrder = new PricedOrder(order, 1, 0);

        assertAll(
                () -> assertEquals(order, pricedOrder.getOrder()),
                () -> assertEquals(1, pricedOrder.getOriginalPrice()),
                () -> assertEquals(0, pricedOrder.getDiscountedPrice())
        );
    }

    @Test
    public void constructor_shouldThrowException_ifOrderIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new PricedOrder(null, 1, 0)
        );

        assertEquals("Заказ не должен быть null.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifOriginalPriceIsZero() {
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "Pyramid", 1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new PricedOrder(order, 0, 0)
        );

        assertEquals("Исходная цена заказа должна быть больше 0. Получено: 0.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifOriginalPriceIsLessThanZero() {
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "Pyramid", 1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new PricedOrder(order, -1, 0)
        );

        assertEquals("Исходная цена заказа должна быть больше 0. Получено: -1.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifDiscountedPriceIsLessThanZero() {
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "Pyramid", 1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new PricedOrder(order, 1, -1)
        );

        assertEquals("Цена со скидкой должна быть от 0 до исходной цены (1). Получено: -1.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifDiscountedPriceIsGreaterThanOriginalPrice() {
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 16, 0, 22), "Pyramid", 1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new PricedOrder(order, 1, 2)
        );

        assertEquals("Цена со скидкой должна быть от 0 до исходной цены (1). Получено: 2.", exception.getMessage());
    }
}
