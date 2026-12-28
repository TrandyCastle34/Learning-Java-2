package org.example.calculator;

import org.example.model.Order;
import org.example.model.PricedOrder;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.example.calculator.CompanyTotalsCalculator.calculateTotals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CompanyTotalsCalculatorTest {
    private static PricedOrder pricedOrder(String companyName, int discountedPrice) {
        Order order = new Order(LocalDateTime.of(2021, 2, 9, 10, 0), companyName, 10);

        return new PricedOrder(order, 500, discountedPrice);
    }

    @Test
    public void calculateTotals_shouldSumPrices_ifCompanyHasSeveralOrders() {
        List<PricedOrder> pricedOrders = List.of(pricedOrder("Atomic", 100), pricedOrder("Atomic", 250));

        Map<String, Integer> expected = Map.of("Atomic", 350);

        Map<String, Integer> result = calculateTotals(pricedOrders);

        assertEquals(expected, result);
    }

    @Test
    public void calculateTotals_shouldKeepTotalsSeparate_ifCompaniesAreDifferent() {
        List<PricedOrder> pricedOrders = List.of(pricedOrder("Atomic", 100), pricedOrder("Electricity", 250));

        Map<String, Integer> expected = Map.of("Atomic", 100, "Electricity" ,250);

        Map<String, Integer> result = calculateTotals(pricedOrders);

        assertEquals(expected, result);
    }

    @Test
    public void calculateTotals_shouldThrowException_ifOrdersAreNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> calculateTotals(null));

        assertEquals("Список заказов не должен быть null или пустым.", exception.getMessage());
    }

    @Test
    public void calculateTotals_shouldThrowException_ifOrdersAreEmpty() {

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> calculateTotals(List.of()));

        assertEquals("Список заказов не должен быть null или пустым.", exception.getMessage());
    }
}
