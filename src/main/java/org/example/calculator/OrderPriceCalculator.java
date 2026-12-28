package org.example.calculator;

import org.example.model.Order;
import org.example.model.PricedOrder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrderPriceCalculator {
    private final int initialDiscountPercent;
    private final int discountStepPercent;
    private final int cementPricePerKg;

    public OrderPriceCalculator(int initialDiscountPercent, int discountStepPercent, int cementPricePerKg) {
        if (initialDiscountPercent < 0 || initialDiscountPercent > 100) {
            throw new IllegalArgumentException("Начальная скидка должна быть от 0 до 100%. Получено: " +
                    initialDiscountPercent + "%.");
        }

        if (discountStepPercent < 0 || discountStepPercent > initialDiscountPercent) {
            throw new IllegalArgumentException("Шаг скидки должен быть от 0 до начальной скидки (" +
                    initialDiscountPercent + "%). Получено: " + discountStepPercent + ".");
        }

        if (cementPricePerKg <= 0) {
            throw new IllegalArgumentException("Цена за кг цемента должна быть больше 0. Получено: " +
                    cementPricePerKg + ".");
        }

        this.initialDiscountPercent = initialDiscountPercent;
        this.discountStepPercent = discountStepPercent;
        this.cementPricePerKg = cementPricePerKg;
    }

    public List<PricedOrder> calculatePrices(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            throw new IllegalArgumentException("Список заказов не должен быть null или пустым.");
        }

        List<Order> ordersBySubmissionTime = orders.stream()
                .sorted(Comparator.comparing(Order::getSubmittedAt))
                .toList();

        List<PricedOrder> pricedOrders = new ArrayList<>();

        int currentDiscount = initialDiscountPercent;

        for (Order order : ordersBySubmissionTime) {
            int originalPrice = order.getCementQuantityKg() * cementPricePerKg;
            int discountedPrice = originalPrice * (100 - currentDiscount) / 100;

            pricedOrders.add(new PricedOrder(order, originalPrice, discountedPrice));

            currentDiscount = Math.max(0, currentDiscount - discountStepPercent);
        }

        return pricedOrders;
    }
}
