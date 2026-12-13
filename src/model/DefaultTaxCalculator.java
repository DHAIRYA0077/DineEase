package model;

/**
 * Standard GST tax calculator implementation.
 * Demonstrates:
 * 1. Interface implementation (Abstraction).
 * 2. Method Overriding of interface methods.
 * 3. Method Overloading for tax calculation.
 */
public class DefaultTaxCalculator implements TaxCalculator {
    private double taxRate; // percentage, e.g., 5.0 for 5%

    public DefaultTaxCalculator() {
        this(5.0); // Default 5% Restaurant GST
    }

    public DefaultTaxCalculator(double taxRate) {
        setTaxRate(taxRate);
    }

    public void setTaxRate(double taxRate) {
        if (taxRate < 0 || taxRate > 100) {
            throw new IllegalArgumentException("Tax rate must be between 0 and 100.");
        }
        this.taxRate = taxRate;
    }

    @Override
    public double getTaxRate() {
        return taxRate;
    }

    /**
     * Calculates tax with the instance default rate.
     */
    @Override
    public double calculateTax(double subtotal) {
        return calculateTax(subtotal, this.taxRate);
    }

    /**
     * Method Overloaded: Calculates tax with explicitly provided rate.
     */
    @Override
    public double calculateTax(double subtotal, double customRate) {
        if (subtotal <= 0 || customRate <= 0) return 0.0;
        double tax = (subtotal * customRate) / 100.0;
        return Math.round(tax * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return String.format("GST (%.1f%%)", taxRate);
    }
}
