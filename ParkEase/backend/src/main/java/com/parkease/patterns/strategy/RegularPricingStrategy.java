package com.parkease.patterns.strategy;

/** STRATEGY PATTERN - Concrete Strategy. Used for Regular and Accessible spots. */
public class RegularPricingStrategy implements PricingStrategy {

    @Override
    public double calculatePrice(double hourlyRate, int hours) {
        return hourlyRate * hours;
    }

    @Override
    public String getName() {
        return "RegularPricingStrategy";
    }

    @Override
    public String getDescription() {
        return "Hourly rate x hours";
    }
}
