package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Order {
    private final LocalDateTime submittedAt;
    private final String companyName;
    private final int cementQuantityKg;

    public Order(LocalDateTime submittedAt, String companyName, int cementQuantityKg) {
        if (submittedAt == null) {
            throw new IllegalArgumentException("Дата не должна быть null.");
        }

        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Название не должно быть null или пустым.");
        }

        if (cementQuantityKg <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше 0. Получено: " + cementQuantityKg + ".");
        }

        this.submittedAt = submittedAt;
        this.companyName = companyName;
        this.cementQuantityKg = cementQuantityKg;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Order order = (Order) o;
        return cementQuantityKg == order.cementQuantityKg && Objects.equals(submittedAt, order.submittedAt) &&
                Objects.equals(companyName, order.companyName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(submittedAt, companyName, cementQuantityKg);
    }

    @Override
    public String toString() {
        return "Order{" +
                "submittedAt=" + submittedAt +
                ", companyName='" + companyName + '\'' +
                ", cementQuantityKg=" + cementQuantityKg +
                '}';
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public int getCementQuantityKg() {
        return cementQuantityKg;
    }

    public String getCompanyName() {
        return companyName;
    }
}
