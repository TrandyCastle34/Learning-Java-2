package org.example;

import org.example.calculator.CompanyTotalsCalculator;
import org.example.calculator.OrderPriceCalculator;
import org.example.model.Order;
import org.example.model.PricedOrder;
import org.example.source.HashDelimitedFileOrderSource;
import org.example.source.OrderSource;
import org.example.writer.CompanyTotalsWriter;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        OrderSource orderSource = new HashDelimitedFileOrderSource();
        List<Order> orders = orderSource.read("data/discount_day_without_ext");
        System.out.println("Прочитано " + orders.size() + " заказов.");

        OrderPriceCalculator priceCalculator = new OrderPriceCalculator(50, 5, 30);
        List<PricedOrder> pricedOrders = priceCalculator.calculatePrices(orders);
        System.out.println("Рассчитаны цены для " + pricedOrders.size() + " заказов.");

        Map<String, Integer> companyTotals = CompanyTotalsCalculator.calculateTotals(pricedOrders);
        System.out.println(companyTotals.size() + " компаний заказали цемент.");

        String filePath = "data/result.txt";
        CompanyTotalsWriter.write(companyTotals, filePath);
        System.out.println("Результат записан в " + filePath);
    }
}

