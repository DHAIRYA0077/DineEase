package service;

import dao.BillDAO;
import dao.PaymentDAO;
import model.*;
import utils.AppConstants;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Service managing Billing and Payment Confirmation.
 * Demonstrates:
 * 1. Polymorphism - Uses Discount strategy subclasses and TaxCalculator for dynamic pricing.
 * 2. Transaction Safety - Delegates atomic commit/rollback payment processing to PaymentDAO.
 * 3. Professional receipt formatting.
 */
public class BillingService {
    private final BillDAO billDAO;
    private final PaymentDAO paymentDAO;

    public BillingService() {
        this.billDAO = new BillDAO();
        this.paymentDAO = new PaymentDAO();
    }

    public BillingService(BillDAO billDAO, PaymentDAO paymentDAO) {
        this.billDAO = billDAO;
        this.paymentDAO = paymentDAO;
    }

    /**
     * Generates or retrieves a Bill for an Order with custom tax and discount strategies.
     */
    public Bill prepareBill(Order order, TaxCalculator taxCalculator, Discount discount) throws SQLException {
        if (order == null) {
            throw new IllegalArgumentException("Cannot prepare bill for null order.");
        }

        // Check if bill already exists for this order
        Bill existingBill = billDAO.getBillByOrderId(order.getOrderId());
        if (existingBill != null) {
            existingBill.setSubtotal(order.getTotalAmount());
            existingBill.computeTotals(taxCalculator, discount);
            billDAO.updateBill(existingBill);
            existingBill.setOrder(order);
            return existingBill;
        }

        Bill newBill = new Bill();
        newBill.setBillNumber(billDAO.generateNextBillNumber());
        newBill.setOrderId(order.getOrderId());
        newBill.setOrder(order);
        newBill.setSubtotal(order.getTotalAmount());
        newBill.setBillStatus(BillStatus.PENDING);
        newBill.computeTotals(taxCalculator, discount);

        billDAO.createBill(newBill);
        return newBill;
    }

    /**
     * Confirms payment using transaction-safe atomic operation.
     * Guaranteed: Marks bill as PAID, order as COMPLETED, and table as AVAILABLE.
     */
    public boolean confirmPayment(Bill bill, PaymentMethod paymentMethod, String transactionRef, int tableId) throws SQLException {
        if (bill == null) {
            throw new IllegalArgumentException("Bill cannot be null.");
        }
        if (bill.getBillStatus() == BillStatus.PAID) {
            throw new IllegalStateException("Bill " + bill.getBillNumber() + " is already marked as PAID.");
        }

        Payment payment = new Payment(
                bill.getBillId(),
                paymentMethod,
                bill.getFinalAmount(),
                transactionRef
        );

        boolean success = paymentDAO.processPaymentTransaction(payment, bill.getOrderId(), tableId);
        if (success) {
            bill.setBillStatus(BillStatus.PAID);
        }
        return success;
    }

    public Bill getBillByOrderId(int orderId) throws SQLException {
        return billDAO.getBillByOrderId(orderId);
    }

    public Bill getBillById(int billId) throws SQLException {
        return billDAO.getBillById(billId);
    }

    public List<Bill> getAllBills() throws SQLException {
        return billDAO.getAllBills();
    }

    public List<Payment> getAllPayments() throws SQLException {
        return paymentDAO.getAllPayments();
    }

    public List<Payment> getPaymentsByBillId(int billId) throws SQLException {
        return paymentDAO.getPaymentsByBillId(billId);
    }

    public double getTodayRevenue() throws SQLException {
        return billDAO.getTodayTotalRevenue();
    }

    /**
     * Formats a professional text-based receipt suitable for printing or previewing.
     */
    public String generateReceiptText(Bill bill, Order order, Payment payment) {
        if (bill == null) {
            throw new IllegalArgumentException("Cannot generate receipt for null bill.");
        }
        StringBuilder sb = new StringBuilder();
        String line = "================================================\n";
        String dash = "------------------------------------------------\n";

        sb.append(line);
        sb.append(String.format("%32s\n", AppConstants.RESTAURANT_NAME));
        sb.append(String.format("%35s\n", AppConstants.RESTAURANT_TAGLINE));
        sb.append(String.format("%37s\n", AppConstants.RESTAURANT_ADDRESS));
        sb.append(String.format("%29s | GST: %s\n", AppConstants.RESTAURANT_PHONE, AppConstants.RESTAURANT_GSTIN));
        sb.append(line);

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy hh:mm a");
        String dateStr = bill.getBillDate() != null ? sdf.format(bill.getBillDate()) : sdf.format(new Date());

        sb.append(String.format("Bill No   : %-18s Date: %s\n", bill.getBillNumber(), dateStr));
        sb.append(String.format("Order ID  : #%-17d Table: %s\n", bill.getOrderId(),
                order != null && order.getTableNumber() != null ? order.getTableNumber() : "N/A"));

        if (order != null && order.getCustomer() != null && order.getCustomer().getName() != null) {
            sb.append(String.format("Customer  : %-18s Phone: %s\n",
                    order.getCustomer().getName(),
                    order.getCustomer().getPhone() != null ? order.getCustomer().getPhone() : "N/A"));
        }
        sb.append(dash);
        sb.append(String.format("%-22s %5s %8s %10s\n", "Item Name", "Qty", "Price", "Amount"));
        sb.append(dash);

        if (order != null && order.getItems() != null) {
            for (OrderItem it : order.getItems()) {
                String name = it.getItemName() != null ? it.getItemName() : "Item";
                if (name.length() > 22) {
                    name = name.substring(0, 19) + "...";
                }
                sb.append(String.format("%-22s %5d %8.2f %10.2f\n",
                        name, it.getQuantity(), it.getUnitPrice(), it.getSubtotal()));
            }
        }

        sb.append(dash);
        sb.append(String.format("%36s: %10.2f\n", "Subtotal", bill.getSubtotal()));
        sb.append(String.format("%36s: %10.2f\n", String.format("Tax (GST %.1f%%)", bill.getTaxPercentage()), bill.getTaxAmount()));

        if (bill.getDiscountAmount() > 0) {
            sb.append(String.format("%36s: -%9.2f\n", String.format("Discount (%s)", bill.getDiscountType()), bill.getDiscountAmount()));
        }

        sb.append(line);
        sb.append(String.format("%36s: ₹%9.2f\n", "TOTAL PAYABLE", bill.getFinalAmount()));
        sb.append(line);

        sb.append(String.format("Bill Status   : %s\n", bill.getBillStatus()));
        if (payment != null) {
            sb.append(String.format("Payment Mode  : %s\n", payment.getPaymentMethod()));
            if (payment.getTransactionReference() != null && !payment.getTransactionReference().isEmpty()) {
                sb.append(String.format("Txn Reference : %s\n", payment.getTransactionReference()));
            }
        }

        sb.append("\n");
        sb.append(String.format("%34s\n", "Thank you for dining with us!"));
        sb.append(String.format("%32s\n", "Please visit again!"));
        sb.append(line);

        return sb.toString();
    }
}
