package com.bmitracker.model;

import com.bmitracker.exception.UnrealisticMetricsException;

import java.time.LocalDate;

public record BmiMeasurement(
        LocalDate date,
        double weightKg,
        double heightCm,
        double bmi,
        BmiCategory category
) implements Comparable<BmiMeasurement> {

    public BmiMeasurement {
        if (weightKg <= 0 || heightCm <= 0) {
            throw new IllegalArgumentException("Вес и рост должны быть строго больше нуля.");
        }
        if (date == null || category == null) {
            throw new IllegalArgumentException("Дата и категория не могут быть null.");
        }
        if (heightCm < 50.0 || heightCm > 272.0) {
            throw new UnrealisticMetricsException(
                    String.format("Нереалистичный рост: %.1f см (допустимо от 50 до 272 см).", heightCm)
            );
        }
        if (weightKg < 10.0 || weightKg > 500.0) {
            throw new UnrealisticMetricsException(
                    String.format("Нереалистичный вес: %.1f кг (допустимо от 10 до 500 кг).", weightKg)
            );
        }
    }

    @Override
    public int compareTo(BmiMeasurement other) {
        return Double.compare(this.bmi, other.bmi);
    }

    @Override
    public String toString() {
        return String.format("%s | %.1f кг, %.1f см | ИМТ: %.2f (%s)",
                date, weightKg, heightCm, bmi, category.getDescription());
    }
}