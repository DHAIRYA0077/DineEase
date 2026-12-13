package model;

import java.sql.Timestamp;

/**
 * Bill class representing the financial invoice for a customer dining order.
 * Demonstrates:
 * 1. Abstraction - Implements Billable interface.
 * 2. Encapsulation - Private fields with validation and calculation methods.
 * 3. Method Overloading - Multiple calculate amounts methods.
 */
public class Bill implements Billable {
    private int billId;
    private String billNumber;
    private int orderId;
    private Order order;
    private double subtotal;
    private double taxPercentage;
    private double taxAmount;
    private String discountType;
    private double discountAmount;
    private double finalAmount;
    private BillStatus billStatus;
    private Timestamp billDate;

    public Bill() {
        this.billStatus = BillStatus.PENDING;
        this.taxPercentage = 5.0;
        this.discountType = "NONE";
    }

    public Bill(int billId, String billNumber, int orderId, double subtotal, double taxPercentage,
                double taxAmount, String discountType, double discountAmount, double finalAmount,
                BillStatus billStatus, Timestamp billDate) {
        this.billId = billId;
        this.billNumber = billNumber;
        this.orderId = orderId;
        this.subtotal = subtotal;
        this.taxPercentage = taxPercentage;
        this.taxAmount = taxAmount;
        this.discountType = discountType != null ? discountType : "NONE";
        this.discountAmount = discountAmount;
        this.finalAmount = finalAmount;
        this.billStatus = billStatus != null ? billStatus : BillStatus.PENDING;
        this.billDate = billDate;
    }

    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public String getBillNumber() {
        return billNumber;
    }

    public void setBillNumber(String billNumber) {
        this.billNumber = billNumber;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
        if (order != null) {
            this.orderId = order.getOrderId();
        }
    }

    @Override
    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Subtotal cannot be negative.");
        }
        this.subtotal = Math.round(subtotal * 100.0) / 100.0;
    }

    public double getTaxPercentage() {
        return taxPercentage;
    }

    public void setTaxPercentage(double taxPercentage) {
        this.taxPercentage = taxPercentage;
    }

    @Override
    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = Math.round(taxAmount * 100.0) / 100.0;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType != null ? discountType : "NONE";
    }

    @Override
    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = Math.round(discountAmount * 100.0) / 100.0;
    }

    @Override
    public double getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(double finalAmount) {
        this.finalAmount = Math.round(finalAmount * 100.0) / 100.0;
    }

    public BillStatus getBillStatus() {
        return billStatus;
    }

    public void setBillStatus(BillStatus billStatus) {
        this.billStatus = billStatus != null ? billStatus : BillStatus.PENDING;
    }

    public Timestamp getBillDate() {
        return billDate;
    }

    public void setBillDate(Timestamp billDate) {
        this.billDate = billDate;
    }

    /**
     * Polymorphic method overloading: recalculate final amounts given tax & discount objects
     */
    public void computeTotals(TaxCalculator taxCalc, Discount discount) {
        if (taxCalc != null) {
            this.taxPercentage = taxCalc.getTaxRate();
            this.taxAmount = taxCalc.calculateTax(this.subtotal);
        } else {
            this.taxAmount = 0.0;
        }

        if (discount != null) {
            this.discountType = discount.getDiscountType();
            this.discountAmount = discount.calculateDiscount(this.subtotal);
        } else {
            this.discountType = "NONE";
            this.discountAmount = 0.0;
        }

        double total = this.subtotal + this.taxAmount - this.discountAmount;
        this.finalAmount = Math.max(0.0, Math.round(total * 100.0) / 100.0);
    }

    @Override
    public String toString() {
        return String.format("Bill %s [Order #%d] Final: ₹%.2f (%s)", billNumber, orderId, finalAmount, billStatus);
    }
}
