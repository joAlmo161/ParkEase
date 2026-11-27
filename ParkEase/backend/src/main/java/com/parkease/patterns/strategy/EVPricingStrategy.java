package com.parkease.patterns.strategy;

/** STRATEGY PATTERN - Concrete Strategy. EV spots add a one-time charger connection fee. */
public class EVPricingStrategy implements PricingStrategy {

    private static final double CHARGER_FEE = 5.0;

    @Override
    public double calculatePrice(double hourlyRate, int hours) {
        return hourlyRate * hours + CHARGER_FEE;
    }

    @Override
    public String getName() {
        return "EVPricingStrategy";
    }

    @Override
    public String getDescription() {
        return "Hourly rate x hours + " + (int) CHARGER_FEE + " SAR charger connection fee";
    }
}
