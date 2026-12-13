package model;

/**
 * Abstract class representing a Discount strategy.
 * Demonstrates:
 * 1. Abstraction - Abstract base class defining contract for discount calculations.
 * 2. Polymorphism - Subclasses implement specific discount algorithms via method overriding.
 */
public abstract class Discount {
    private String discountName;

    public Discount(String discountName) {
        this.discountName = discountName;
    }

    public String getDiscountName() {
        return discountName;
    }

    public void setDiscountName(String discountName) {
        this.discountName = discountName;
    }

    /**
     * Abstract method to calculate discount amount based on given subtotal.
     * Demonstrates Polymorphism (dynamic method dispatch).
     *
     * @param subtotal the gross amount before discounts
     * @return discount value in currency units
     */
    public abstract double calculateDiscount(double subtotal);

    /**
     * Returns type identifier e.g. "PERCENTAGE", "FLAT", "NONE".
     */
    public abstract String getDiscountType();

    @Override
    public String toString() {
        return discountName;
    }
}
