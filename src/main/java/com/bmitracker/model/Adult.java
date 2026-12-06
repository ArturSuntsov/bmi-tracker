package com.bmitracker.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class Adult extends Person {
    public Adult(String name, double weightKg, double heightCm) {
        super(name, weightKg, heightCm);
    }

    @JsonCreator
    public Adult(
            @JsonProperty("name") String name,
            @JsonProperty("history") List<BmiMeasurement> history
    ) {
        super(name, history);
    }

    @Override
    public BmiCategory determineCategory(double bmi) {
        if (bmi < 18.5) {
            return BmiCategory.UNDERWEIGHT;
        }
        if (bmi < 25.0) {
            return BmiCategory.NORMAL;
        }
        if (bmi < 30.0) {
            return BmiCategory.OVERWEIGHT;
        }
        return BmiCategory.OBESE;
    }
}