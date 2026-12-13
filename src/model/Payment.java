package model;

import java.sql.Timestamp;

/**
 * Payment class representing a financial payment confirmation for a Bill.
 * Demonstrates: Encapsulation - Private fields with validation and status tracking.
 */
public class Payment {
    private int paymentId;
    private int billId;
    private String billNumber;
    private PaymentMethod paymentMethod;
    private double amountPaid;
    private PaymentStatus paymentStatus;
    private String transactionReference;
    private Timestamp paymentDate;

    public Payment() {
        this.paymentMethod = PaymentMethod.CASH;
        this.paymentStatus = PaymentStatus.PAID;
    }

    public Payment(int paymentId, int billId, PaymentMethod paymentMethod, double amountPaid,
                   PaymentStatus paymentStatus, String transactionReference, Timestamp paymentDate) {
        this.paymentId = paymentId;
        this.billId = billId;
        this.paymentMethod = paymentMethod != null ? paymentMethod : PaymentMethod.CASH;
        setAmountPaid(amountPaid);
        this.paymentStatus = paymentStatus != null ? paymentStatus : PaymentStatus.PAID;
        this.transactionReference = transactionReference;
        this.paymentDate = paymentDate;
    }

    public Payment(int billId, PaymentMethod paymentMethod, double amountPaid, String transactionReference) {
        this(0, billId, paymentMethod, amountPaid, PaymentStatus.PAID, transactionReference, null);
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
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

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod != null ? paymentMethod : PaymentMethod.CASH;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        if (amountPaid < 0) {
            throw new IllegalArgumentException("Payment amount cannot be negative.");
        }
        this.amountPaid = Math.round(amountPaid * 100.0) / 100.0;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus != null ? paymentStatus : PaymentStatus.PAID;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference != null ? transactionReference.trim() : "";
    }

    public Timestamp getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Timestamp paymentDate) {
        this.paymentDate = paymentDate;
    }

    @Override
    public String toString() {
        return String.format("Payment #%d | Bill #%d | %s: ₹%.2f [%s]",
                paymentId, billId, paymentMethod, amountPaid, paymentStatus);
    }
}
