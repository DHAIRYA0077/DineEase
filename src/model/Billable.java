package model;

/**
 * Interface defining contract for entities that can be billed.
 * Demonstrates: Abstraction.
 */
public interface Billable {
    double getSubtotal();
    double getTaxAmount();
    double getDiscountAmount();
    double getFinalAmount();
}
