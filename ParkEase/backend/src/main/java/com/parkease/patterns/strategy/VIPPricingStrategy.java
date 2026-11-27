package com.parkease.patterns.strategy;

/** STRATEGY PATTERN - Concrete Strategy. VIP spots are billed for at least 2 hours. */
public class VIPPricingStrategy implements PricingStrategy {

    private static final int MINIMUM_HOURS = 2;

    @Override
    public double calculatePrice(double hourlyRate, int hours) {
        return hourlyRate * Math.max(hours, MINIMUM_HOURS);
    }

    @Override
    public String getName() {
        return "VIPPricingStrategy";
    }

    @Override
    public String getDescription() {
        return "Hourly rate x hours, minimum " + MINIMUM_HOURS + " hours billed";
    }
}
