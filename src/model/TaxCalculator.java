package model;

/**
 * Interface for calculating taxes.
 * Demonstrates:
 * 1. Abstraction - Decouples tax calculation logic from billing entities.
 * 2. Polymorphism via Method Overloading - Multiple calculateTax signatures.
 */
public interface TaxCalculator {
    /**
     * Calculates tax using the default configured rate.
     * @param subtotal base amount
     * @return tax amount
     */
    double calculateTax(double subtotal);

    /**
     * Calculates tax using a custom specified percentage rate.
     * Method Overloading example for Polymorphism requirement.
     * @param subtotal base amount
     * @param customRate percentage rate (e.g. 5.0 for 5%)
     * @return tax amount
     */
    double calculateTax(double subtotal, double customRate);

    /**
     * Gets current active tax rate percentage.
     */
    double getTaxRate();
}
