package model;

/**
 * Null Object pattern implementation for Discount when no discount is applied.
 * Demonstrates: Inheritance (extends Discount) and Polymorphism.
 */
public class NoDiscount extends Discount {

    public NoDiscount() {
        super("No Discount");
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return 0.0;
    }

    @Override
    public String getDiscountType() {
        return "NONE";
    }
}
