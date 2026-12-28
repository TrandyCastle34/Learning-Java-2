package org.example.model;

import java.util.Objects;

public class PricedOrder {
    private final Order order;
    private final int originalPrice;
    private final int discountedPrice;

    public PricedOrder(Order order, int originalPrice, int discountedPrice) {
        if (order == null) {
            throw new IllegalArgumentException("Заказ не должен быть null.");
        }

        if (originalPrice <= 0) {
            throw new IllegalArgumentException("Исходная цена заказа должна быть больше 0. Получено: " +
                    originalPrice + ".");
        }

        if (discountedPrice < 0 || discountedPrice > originalPrice) {
            throw new IllegalArgumentException("Цена со скидкой должна быть от 0 до исходной цены (" + originalPrice +
                    "). Получено: " + discountedPrice + ".");
        }

        this.order = order;
        this.originalPrice = originalPrice;
        this.discountedPrice = discountedPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PricedOrder that = (PricedOrder) o;
        return originalPrice == that.originalPrice && discountedPrice == that.discountedPrice &&
                Objects.equals(order, that.order);
    }

    @Override
    public int hashCode() {
        return Objects.hash(order, originalPrice, discountedPrice);
    }

    @Override
    public String toString() {
        return "PricedOrder{" +
                "order=" + order +
                ", originalPrice=" + originalPrice +
                ", discountedPrice=" + discountedPrice +
                '}';
    }

    public Order getOrder() {
        return order;
    }

    public int getOriginalPrice() {
        return originalPrice;
    }

    public int getDiscountedPrice() {
        return discountedPrice;
    }
}
