package model;

/**
 * Concrete implementation of flat amount discount.
 * Demonstrates: Inheritance (extends Discount) and Polymorphism (overrides calculateDiscount).
 */
public class FlatDiscount extends Discount {
    private double flatAmount;

    public FlatDiscount(double flatAmount) {
        super(String.format("₹%.0f Flat Off", flatAmount));
        setFlatAmount(flatAmount);
    }

    public FlatDiscount(String name, double flatAmount) {
        super(name);
        setFlatAmount(flatAmount);
    }

    public double getFlatAmount() {
        return flatAmount;
    }

    public void setFlatAmount(double flatAmount) {
        if (flatAmount < 0) {
            throw new IllegalArgumentException("Flat discount amount cannot be negative.");
        }
        this.flatAmount = flatAmount;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        if (subtotal <= 0) return 0.0;
        // Discount cannot exceed subtotal
        return Math.min(subtotal, Math.round(flatAmount * 100.0) / 100.0);
    }

    @Override
    public String getDiscountType() {
        return "FLAT";
    }
}
