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

    public static final double MIN_HEIGHT_CM = 50.0;
    public static final double MAX_HEIGHT_CM = 272.0;
    public static final double MIN_WEIGHT_KG = 10.0;
    public static final double MAX_WEIGHT_KG = 500.0;

    public BmiMeasurement {
        if (weightKg <= 0 || heightCm <= 0) {
            throw new IllegalArgumentException("Вес и рост должны быть строго больше нуля.");
        }
        if (date == null || category == null) {
            throw new IllegalArgumentException("Дата и категория не могут быть null.");
        }
        if (heightCm < MIN_HEIGHT_CM || heightCm > MAX_HEIGHT_CM) {
            throw new UnrealisticMetricsException(
                    String.format("Нереалистичный рост: %.1f см (допустимо от %.0f до %.0f см).",
                            heightCm, MIN_HEIGHT_CM, MAX_HEIGHT_CM)
            );
        }
        if (weightKg < MIN_WEIGHT_KG || weightKg > MAX_WEIGHT_KG) {
            throw new UnrealisticMetricsException(
                    String.format("Нереалистичный вес: %.1f кг (допустимо от %.0f до %.0f кг).",
                            weightKg, MIN_WEIGHT_KG, MAX_WEIGHT_KG)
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