package org.example.calculator;

import org.example.model.Order;
import org.example.model.PricedOrder;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderPriceCalculatorTest {
    @Test
    public void constructor_shouldNotThrowException_ifParametersAreMinimal() {
        assertDoesNotThrow(() -> new OrderPriceCalculator(0, 0, 1));
    }

    @Test
    public void constructor_shouldNotThrowException_ifDiscountAndStepAreMaximal() {
        assertDoesNotThrow(() -> new OrderPriceCalculator(100, 100, 1));
    }

    @Test
    public void constructor_shouldThrowException_ifInitialDiscountPercentIsLessThanZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new OrderPriceCalculator(-1, 0, 1)
        );

        assertEquals("Начальная скидка должна быть от 0 до 100%. Получено: -1%.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifInitialDiscountPercentIsGreaterThan100() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new OrderPriceCalculator(101, 0, 1)
        );

        assertEquals("Начальная скидка должна быть от 0 до 100%. Получено: 101%.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifDiscountStepPercentIsLessThanZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new OrderPriceCalculator(0, -1, 1)
        );

        assertEquals("Шаг скидки должен быть от 0 до начальной скидки (0%). Получено: -1.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifDiscountStepPercentIsGreaterThanInitialDiscountPercent() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new OrderPriceCalculator(0, 1, 1)
        );

        assertEquals("Шаг скидки должен быть от 0 до начальной скидки (0%). Получено: 1.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifCementPricePerKgIsZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new OrderPriceCalculator(0, 0, 0)
        );

        assertEquals("Цена за кг цемента должна быть больше 0. Получено: 0.", exception.getMessage());
    }

    @Test
    public void constructor_shouldThrowException_ifCementPricePerKgIsLessThanZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new OrderPriceCalculator(0, 0, -1)
        );

        assertEquals("Цена за кг цемента должна быть больше 0. Получено: -1.", exception.getMessage());
    }

    private static Order orderAt(int hour) {
        return new Order(LocalDateTime.of(2021, 2, 9, hour, 0), "Pyramid", 10);
    }

    @Test
    public void calculatePrices_shouldDecreaseDiscountByStep_ifSeveralOrders() {
        OrderPriceCalculator calculator = new OrderPriceCalculator(50, 20, 10);
        List<Order> orders = List.of(orderAt(10), orderAt(11), orderAt(12));

        List<PricedOrder> expected = List.of(
                new PricedOrder(orderAt(10), 100, 50),
                new PricedOrder(orderAt(11), 100, 70),
                new PricedOrder(orderAt(12), 100, 90)
        );

        List<PricedOrder> result = calculator.calculatePrices(orders);

        assertEquals(expected, result);
    }

    @Test
    public void calculatePrices_shouldApplyInitialDiscount_ifSingleOrder() {
        OrderPriceCalculator calculator = new OrderPriceCalculator(50, 20, 10);
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 10, 0), "Pyramid", 10);

        List<PricedOrder> expected = List.of(new PricedOrder(order, 100, 50));

        List<PricedOrder> result = calculator.calculatePrices(List.of(order));

        assertEquals(expected, result);
    }

    @Test
    public void calculatePrices_shouldNotApplyDiscount_ifDiscountReachedZero() {
        OrderPriceCalculator calculator = new OrderPriceCalculator(50, 25, 10);
        List<Order> orders = List.of(orderAt(10), orderAt(11), orderAt(12), orderAt(13));

        List<PricedOrder> expected = List.of(
                new PricedOrder(orderAt(10), 100, 50),
                new PricedOrder(orderAt(11), 100, 75),
                new PricedOrder(orderAt(12), 100, 100),
                new PricedOrder(orderAt(13), 100, 100)

        );

        List<PricedOrder> result = calculator.calculatePrices(orders);

        assertEquals(expected, result);
    }

    @Test
    public void calculatePrices_shouldApplyDiscountsBySubmissionTime_ifOrdersAreUnsorted() {
        OrderPriceCalculator calculator = new OrderPriceCalculator(50, 20, 10);
        List<Order> orders = List.of(orderAt(12), orderAt(11), orderAt(10));

        List<PricedOrder> expected = List.of(
                new PricedOrder(orderAt(10), 100, 50),
                new PricedOrder(orderAt(11), 100, 70),
                new PricedOrder(orderAt(12), 100, 90)
        );

        List<PricedOrder> result = calculator.calculatePrices(orders);

        assertEquals(expected, result);
    }

    @Test
    public void calculatePrices_shouldRoundDown_ifPriceIsNotWhole() {
        OrderPriceCalculator calculator = new OrderPriceCalculator(50, 20, 1);
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 10, 0), "Pyramid", 5);

        List<PricedOrder> expected = List.of(new PricedOrder(order, 5, 2));

        List<PricedOrder> result = calculator.calculatePrices(List.of(order));

        assertEquals(expected, result);
    }

    @Test
    public void calculatePrices_shouldThrowException_ifOrdersAreNull() {
        OrderPriceCalculator calculator = new OrderPriceCalculator(50, 20, 1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculatePrices(null)
        );

        assertEquals("Список заказов не должен быть null или пустым.", exception.getMessage());
    }

    @Test
    public void calculatePrices_shouldThrowException_ifOrdersAreEmpty() {
        OrderPriceCalculator calculator = new OrderPriceCalculator(50, 20, 1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculatePrices(List.of())
        );

        assertEquals("Список заказов не должен быть null или пустым.", exception.getMessage());
    }
}
