package com.parkease.patterns.strategy;

/**
 * STRATEGY PATTERN - the Strategy interface.
 * A family of interchangeable pricing algorithms.
 */
public interface PricingStrategy {

    /** Total price for parking the given number of hours at the given hourly rate (SAR). */
    double calculatePrice(double hourlyRate, int hours);

    /** Name shown in the price breakdown, e.g. "VIPPricingStrategy". */
    String getName();

    /** One-line explanation of the rule, shown to the customer. */
    String getDescription();
}
