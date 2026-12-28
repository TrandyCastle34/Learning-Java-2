package org.example.calculator;

import org.example.model.PricedOrder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CompanyTotalsCalculator {

    public static Map<String, Integer> calculateTotals(List<PricedOrder> pricedOrders) {
        if (pricedOrders == null || pricedOrders.isEmpty()) {
            throw new IllegalArgumentException("Список заказов не должен быть null или пустым.");
        }

        Map<String, Integer> companyTotalPrices = new HashMap<>();

        for (PricedOrder pricedOrder : pricedOrders) {
            companyTotalPrices.merge(
                    pricedOrder.getOrder().getCompanyName(),
                    pricedOrder.getDiscountedPrice(),
                    Integer::sum
            );
        }

        return companyTotalPrices;
    }
}


