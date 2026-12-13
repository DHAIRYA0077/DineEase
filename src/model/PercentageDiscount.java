package model;

/**
 * Concrete implementation of percentage-based discount.
 * Demonstrates: Inheritance (extends Discount) and Polymorphism (overrides calculateDiscount).
 */
public class PercentageDiscount extends Discount {
    private double percentage;

    public PercentageDiscount(double percentage) {
        super(String.format("%.0f%% Off Discount", percentage));
        setPercentage(percentage);
    }

    public PercentageDiscount(String name, double percentage) {
        super(name);
        setPercentage(percentage);
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        this.percentage = percentage;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        if (subtotal <= 0) return 0.0;
        double discount = (subtotal * percentage) / 100.0;
        return Math.round(discount * 100.0) / 100.0;
    }

    @Override
    public String getDiscountType() {
        return "PERCENTAGE";
    }
}
