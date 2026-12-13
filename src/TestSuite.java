import database.DatabaseConfig;
import model.*;
import service.AuthService;
import service.BillingService;
import service.OrderService;
import utils.MenuSearcher;
import utils.MenuSorter;
import utils.OrderActionStack;
import utils.ValidationUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Comprehensive Automated Verification Suite for DineEase – Restaurant Management System.
 * Tests OOP principles, DSA algorithms, Table logic, Order editing, Stack undo,
 * Billing calculations, Receipt formatting, and Input Validations.
 */
public class TestSuite {

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("RUNNING DINEEASE RESTAURANT SYSTEM AUTOMATED VERIFICATION SUITE");
        System.out.println("==================================================================");

        int passed = 0;
        int total = 0;

        // Test 1: OOP Encapsulation & Input Validation
        total++;
        try {
            MenuItem item = new MenuItem("Paneer Tikka", "Starters", 240.0, "Marinated cottage cheese", true);
            assert "Paneer Tikka".equals(item.getName());
            assert item.getPrice() == 240.0;

            // Verify encapsulation prevents invalid negative price
            boolean caughtPrice = false;
            try {
                item.setPrice(-50.0);
            } catch (IllegalArgumentException e) {
                caughtPrice = true;
            }
            assert caughtPrice : "Encapsulation must prevent negative price";

            // Verify encapsulation prevents blank name
            boolean caughtName = false;
            try {
                item.setName("");
            } catch (IllegalArgumentException e) {
                caughtName = true;
            }
            assert caughtName : "Encapsulation must prevent empty item name";

            System.out.println("[PASS] 1. OOP Encapsulation: Private fields, validation guards for prices and names");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 1. OOP Encapsulation: " + t.getMessage());
        }

        // Test 2: OOP Inheritance (Person -> Customer, Discount -> Percentage/Flat)
        total++;
        try {
            Customer customer = new Customer(10, "Aarav Sharma", "9876543210", "aarav@example.com");
            assert "Aarav Sharma".equals(customer.getName());
            assert customer instanceof Person;
            assert "Restaurant Dining Customer".equals(customer.getRoleDescription());

            Discount pct = new PercentageDiscount("10% Off", 10.0);
            Discount flat = new FlatDiscount("50 Flat", 50.0);
            assert pct instanceof Discount;
            assert flat instanceof Discount;

            System.out.println("[PASS] 2. OOP Inheritance: Customer extends Person, Discounts extend Discount base");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 2. OOP Inheritance: " + t.getMessage());
        }

        // Test 3: OOP Polymorphism (Method Overriding & Overloading)
        total++;
        try {
            Discount noDisc = new NoDiscount();
            Discount pctDisc = new PercentageDiscount(15.0);
            Discount flatDisc = new FlatDiscount(100.0);

            double subtotal = 800.0;
            // Overridden method calculateDiscount behaves polymorphically
            assert noDisc.calculateDiscount(subtotal) == 0.0 : "No discount must be 0";
            assert pctDisc.calculateDiscount(subtotal) == 120.0 : "15% of 800 should be 120.0";
            assert flatDisc.calculateDiscount(subtotal) == 100.0 : "Flat discount should be 100.0";

            // Method Overloading in TaxCalculator
            TaxCalculator taxCalc = new DefaultTaxCalculator(5.0);
            assert taxCalc.calculateTax(200.0) == 10.0 : "Default 5% of 200 should be 10.0";
            assert taxCalc.calculateTax(200.0, 18.0) == 36.0 : "Overloaded 18% of 200 should be 36.0";

            System.out.println("[PASS] 3. OOP Polymorphism: Method Overriding (Discounts) & Method Overloading (TaxCalculator)");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 3. OOP Polymorphism: " + t.getMessage());
        }

        // Test 4: OOP Abstraction (Interfaces & Abstract Classes)
        total++;
        try {
            OrderOperations orderOps = new Order(1, 1);
            orderOps.addItem(new OrderItem(1, "Dal Makhani", "Main Course", 2, 220.0));
            assert orderOps.calculateTotal() == 440.0;

            Billable billable = new Bill(1, "BILL-TEST", 1, 440.0, 5.0, 22.0, "NONE", 0.0, 462.0, BillStatus.PENDING, null);
            assert billable.getSubtotal() == 440.0;
            assert billable.getFinalAmount() == 462.0;

            System.out.println("[PASS] 4. OOP Abstraction: OrderOperations and Billable contracts implemented cleanly");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 4. OOP Abstraction: " + t.getMessage());
        }

        // Test 5: DSA ArrayList (Dynamic Order Items & Line Calculations)
        total++;
        try {
            Order order = new Order(2, 5);
            order.addItem(new OrderItem(1, "Paneer Tikka", "Starters", 2, 240.0)); // 480.0
            order.addItem(new OrderItem(2, "Butter Naan", "Breads", 4, 50.0));     // 200.0
            order.addItem(new OrderItem(3, "Fresh Lime Soda", "Beverages", 2, 70.0)); // 140.0

            assert order.getItems().size() == 3 : "ArrayList must hold 3 distinct items";
            assert order.calculateTotal() == 820.0 : "Total should be 820.0, got " + order.calculateTotal();

            // Removing an item dynamically updates ArrayList and subtotal
            order.removeItem(3);
            assert order.getItems().size() == 2;
            assert order.calculateTotal() == 680.0;

            System.out.println("[PASS] 5. DSA ArrayList: Dynamic item collection and automatic running total recalculation");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 5. DSA ArrayList: " + t.getMessage());
        }

        // Test 6: DSA HashMap (Fast O(1) Cache for Menu Items)
        total++;
        try {
            Map<Integer, MenuItem> cache = new HashMap<>();
            cache.put(1, new MenuItem(1, "Paneer Tikka", "Starters", 240.0, "", true));
            cache.put(2, new MenuItem(2, "Butter Chicken", "Main Course", 340.0, "", true));
            cache.put(3, new MenuItem(3, "Gulab Jamun", "Desserts", 90.0, "", true));

            assert cache.containsKey(2);
            assert "Butter Chicken".equals(cache.get(2).getName());
            assert cache.size() == 3;

            System.out.println("[PASS] 6. DSA HashMap: O(1) in-memory item lookup and caching");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 6. DSA HashMap: " + t.getMessage());
        }

        // Test 7: DSA Stack (LIFO Undo Mechanism for Order Modifications)
        total++;
        try {
            OrderActionStack stack = new OrderActionStack();
            OrderItem item1 = new OrderItem(10, "Kadai Paneer", "Main Course", 1, 250.0);
            OrderItem item2 = new OrderItem(20, "Garlic Naan", "Breads", 2, 65.0);

            stack.recordAdd(item1);
            stack.recordAdd(item2);
            assert stack.size() == 2;

            // LIFO: last pushed (item2) must pop first
            OrderActionStack.OrderAction lastAction = stack.popLastAction();
            assert lastAction.getItem().getItemId() == 20 : "LIFO Stack must pop item 20 first";
            assert stack.size() == 1;

            OrderActionStack.OrderAction prevAction = stack.popLastAction();
            assert prevAction.getItem().getItemId() == 10;
            assert !stack.hasActions();

            System.out.println("[PASS] 7. DSA Stack: Strict LIFO push/pop for order modification undo operations");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 7. DSA Stack: " + t.getMessage());
        }

        // Test 8: DSA Merge Sort (O(N log N) Ascending and Descending)
        total++;
        try {
            List<MenuItem> items = new ArrayList<>();
            items.add(new MenuItem(1, "Mutton Rogan Josh", "Main Course", 420.0, "", true));
            items.add(new MenuItem(2, "Mineral Water", "Beverages", 30.0, "", true));
            items.add(new MenuItem(3, "Paneer Tikka", "Starters", 240.0, "", true));
            items.add(new MenuItem(4, "Tandoori Roti", "Breads", 25.0, "", true));
            items.add(new MenuItem(5, "Butter Naan", "Breads", 50.0, "", true));

            List<MenuItem> asc = MenuSorter.sort(items, MenuSorter.SortField.PRICE_ASC);
            assert asc.get(0).getPrice() == 25.0 : "Lowest price must be 25.0";
            assert asc.get(asc.size() - 1).getPrice() == 420.0 : "Highest price must be 420.0";

            List<MenuItem> desc = MenuSorter.sort(items, MenuSorter.SortField.PRICE_DESC);
            assert desc.get(0).getPrice() == 420.0 : "Highest price must be first in desc";
            assert desc.get(desc.size() - 1).getPrice() == 25.0 : "Lowest price must be last in desc";

            List<MenuItem> nameSorted = MenuSorter.sort(items, MenuSorter.SortField.NAME_ASC);
            assert "Butter Naan".equals(nameSorted.get(0).getName()) : "First alphabetically should be Butter Naan";

            System.out.println("[PASS] 8. DSA Merge Sort: O(N log N) sorting by price (asc/desc) and name");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 8. DSA Merge Sort: " + t.getMessage());
        }

        // Test 9: DSA Binary Search (O(log N) on Sorted Menu)
        total++;
        try {
            List<MenuItem> sorted = new ArrayList<>();
            sorted.add(new MenuItem(1, "Tandoori Roti", "Breads", 25.0, "", true));
            sorted.add(new MenuItem(2, "Mineral Water", "Beverages", 30.0, "", true));
            sorted.add(new MenuItem(3, "Butter Naan", "Breads", 50.0, "", true));
            sorted.add(new MenuItem(4, "Paneer Tikka", "Starters", 240.0, "", true));
            sorted.add(new MenuItem(5, "Mutton Rogan Josh", "Main Course", 420.0, "", true));

            int idx240 = MenuSearcher.binarySearchByPrice(sorted, 240.0);
            assert idx240 == 3 : "Binary search should find price 240.0 at index 3";

            int idxNotFound = MenuSearcher.binarySearchByPrice(sorted, 500.0);
            assert idxNotFound == -1 : "Binary search should return -1 for non-existent price";

            // Keyword search test
            List<MenuItem> searchRes = MenuSearcher.searchByKeyword(sorted, "roti");
            assert searchRes.size() == 1;
            assert "Tandoori Roti".equals(searchRes.get(0).getName());

            System.out.println("[PASS] 9. DSA Binary Search: O(log N) price lookup and keyword searching");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 9. DSA Binary Search: " + t.getMessage());
        }

        // Test 10: Table Management Logic & Collision Prevention
        total++;
        try {
            Table table = new Table("Table 5", 4, "Main Dining");
            assert table.isAvailable();
            assert !table.isOccupied();

            table.setStatus(TableStatus.OCCUPIED);
            assert table.isOccupied();
            assert !table.isAvailable();

            // Table validation test
            boolean caughtCap = false;
            try {
                table.setSeatingCapacity(0);
            } catch (IllegalArgumentException e) {
                caughtCap = true;
            }
            assert caughtCap : "Seating capacity must be > 0";

            System.out.println("[PASS] 10. Table Management: Status tracking (AVAILABLE/OCCUPIED) and capacity validation");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 10. Table Management: " + t.getMessage());
        }

        // Test 11: Order Lifecycle & Modifiers
        total++;
        try {
            Order order = new Order(1, 2);
            order.addItem(new OrderItem(1, "Veg Biryani", "Main Course", 2, 240.0)); // 480.0

            // Add existing item -> increases quantity
            order.addItem(new OrderItem(1, "Veg Biryani", "Main Course", 1, 240.0)); // total qty = 3 -> 720.0
            assert order.getItems().size() == 1;
            assert order.getItems().get(0).getQuantity() == 3;
            assert order.calculateTotal() == 720.0;

            // Update quantity to 0 -> auto-removes item
            order.updateQuantity(1, 0);
            assert order.getItems().isEmpty();
            assert order.calculateTotal() == 0.0;

            System.out.println("[PASS] 11. Order Lifecycle: Quantity updates, item combining, and 0-qty auto removal");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 11. Order Lifecycle: " + t.getMessage());
        }

        // Test 12: Billing Calculations (Subtotal + Tax - Discount = Final)
        total++;
        try {
            double subtotal = 1000.0;
            TaxCalculator taxCalc5 = new DefaultTaxCalculator(5.0);
            Discount flat50 = new FlatDiscount(50.0);

            Bill bill = new Bill();
            bill.setBillNumber("BILL-DINEEASE-01");
            bill.setOrderId(101);
            bill.setSubtotal(subtotal);
            bill.computeTotals(taxCalc5, flat50);

            // 1000 + 50 (tax) - 50 (discount) = 1000.0
            assert bill.getSubtotal() == 1000.0;
            assert bill.getTaxAmount() == 50.0;
            assert bill.getDiscountAmount() == 50.0;
            assert bill.getFinalAmount() == 1000.0;

            // Test 18% AC GST with 10% discount
            TaxCalculator taxCalc18 = new DefaultTaxCalculator(18.0);
            Discount pct10 = new PercentageDiscount(10.0);
            bill.computeTotals(taxCalc18, pct10);
            // 1000 + 180 (tax) - 100 (discount) = 1080.0
            assert bill.getTaxAmount() == 180.0;
            assert bill.getDiscountAmount() == 100.0;
            assert bill.getFinalAmount() == 1080.0;

            System.out.println("[PASS] 12. Billing Calculation: Precise Subtotal + Tax - Discount = Final Amount");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 12. Billing Calculation: " + t.getMessage());
        }

        // Test 13: Receipt Generator (DineEase Branding & Content)
        total++;
        try {
            BillingService billingService = new BillingService(null, null);
            Order order = new Order(1, 1);
            order.setTableNumber("Table 3");
            Customer customer = new Customer("Vikram Rao", "9812345678", "");
            order.setCustomer(customer);
            order.addItem(new OrderItem(1, "Paneer Butter Masala", "Main Course", 1, 280.0));
            order.addItem(new OrderItem(2, "Butter Naan", "Breads", 2, 50.0));

            Bill bill = new Bill();
            bill.setBillNumber("BILL-20261124-0001");
            bill.setOrderId(1);
            bill.setSubtotal(380.0);
            bill.setTaxPercentage(5.0);
            bill.setTaxAmount(19.0);
            bill.setDiscountType("FLAT");
            bill.setDiscountAmount(30.0);
            bill.setFinalAmount(369.0);
            bill.setBillStatus(BillStatus.PAID);

            Payment payment = new Payment();
            payment.setPaymentMethod(PaymentMethod.UPI);
            payment.setTransactionReference("UPI-TXN-998877");

            String receipt = billingService.generateReceiptText(bill, order, payment);
            assert receipt.contains("DINEEASE RESTAURANT") : "Receipt must contain DINEEASE RESTAURANT branding";
            assert receipt.contains("BILL-20261124-0001") : "Receipt must contain correct bill number";
            assert receipt.contains("Table 3") : "Receipt must display table number";
            assert receipt.contains("Vikram Rao") : "Receipt must display customer name";
            assert receipt.contains("Paneer Butter Masala") : "Receipt must contain ordered dishes";
            assert receipt.contains("369.00") : "Receipt must show correct grand total";
            assert receipt.contains("UPI") : "Receipt must show payment method";

            System.out.println("[PASS] 13. Receipt Generator: Formatted official receipt with DineEase branding and line items");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 13. Receipt Generator: " + t.getMessage());
        }

        // Test 14: Validation Utilities
        total++;
        try {
            assert ValidationUtils.isNotEmpty("Table 1");
            assert !ValidationUtils.isNotEmpty("   ");
            assert !ValidationUtils.isNotEmpty(null);

            assert ValidationUtils.isValidPositiveDouble("240.50");
            assert !ValidationUtils.isValidPositiveDouble("-10");
            assert !ValidationUtils.isValidPositiveDouble("abc");

            assert ValidationUtils.isValidPositiveInteger("4");
            assert !ValidationUtils.isValidPositiveInteger("-2");
            assert !ValidationUtils.isValidPositiveInteger("0");

            assert ValidationUtils.isValidPhone("9876543210");
            assert ValidationUtils.isValidEmail("guest@dineease.com");

            System.out.println("[PASS] 14. Validation Utilities: Comprehensive checks for numbers, text, phone and email");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 14. Validation Utilities: " + t.getMessage());
        }

        // Test 15: Staff User Model (OOP Inheritance & Encapsulation)
        total++;
        try {
            User manager = new User("admin", "admin123", "Restaurant Manager", "MANAGER");
            assert manager instanceof Person;
            assert "admin".equals(manager.getUsername());
            assert "MANAGER".equals(manager.getRole());
            assert "Restaurant Staff (MANAGER)".equals(manager.getRoleDescription());

            boolean caughtEmptyUser = false;
            try {
                manager.setUsername("  ");
            } catch (IllegalArgumentException e) {
                caughtEmptyUser = true;
            }
            assert caughtEmptyUser : "Blank username must throw IllegalArgumentException";

            System.out.println("[PASS] 15. User Model OOP: Person -> User inheritance, roles, and validation");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 15. User Model OOP: " + t.getMessage());
        }

        // Test 16: Staff Authentication Service (Login, Invalid Credentials, Logout)
        total++;
        try {
            AuthService auth = new AuthService(null);
            assert !auth.isLoggedIn();

            User loggedIn = auth.login("admin", "admin123");
            assert loggedIn != null : "Valid credentials must authenticate";
            assert auth.isLoggedIn();
            assert "MANAGER".equals(auth.getCurrentUser().getRole());

            User wrongPass = auth.login("admin", "wrongpass");
            assert wrongPass == null : "Wrong password must return null";

            boolean caughtBlank = false;
            try {
                auth.login("", "admin123");
            } catch (IllegalArgumentException e) {
                caughtBlank = true;
            }
            assert caughtBlank : "Empty username must be rejected";

            auth.logout();
            assert !auth.isLoggedIn();
            assert auth.getCurrentUser() == null;

            System.out.println("[PASS] 16. AuthService: Staff login, credential validation, and logout lifecycle");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 16. AuthService: " + t.getMessage());
        }

        // Test 17: OrderService Stack Undo Edge Cases (0-qty update & combine undo)
        total++;
        try {
            OrderService os = new OrderService(null, null, null);
            Order order = new Order(1, 1);
            MenuItem naan = new MenuItem(11, "Butter Naan", "Breads & Rice", 50.0, "", true);

            os.addItemWithUndo(order, naan, 2);
            os.addItemWithUndo(order, naan, 1); // qty -> 3
            assert order.getItems().get(0).getQuantity() == 3;

            os.updateQuantityWithUndo(order, 11, 0); // removes item
            assert order.getItems().isEmpty() : "Updating qty to 0 must remove item";

            assert os.undoLastAction(order);
            assert order.getItems().size() == 1 : "Undoing 0-qty update must restore item";
            assert order.getItems().get(0).getQuantity() == 3 : "Restored item must have previous qty 3";

            assert os.undoLastAction(order);
            assert order.getItems().get(0).getQuantity() == 2 : "Undoing combined add must revert to qty 2";

            assert os.undoLastAction(order);
            assert order.getItems().isEmpty() : "Undoing initial add must leave order empty";

            System.out.println("[PASS] 17. OrderService Undo Edge Cases: 0-qty removal undo & combined item undo");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 17. OrderService Undo Edge Cases: " + t.getMessage());
        }

        // Test 18: Null-safe Receipt Formatting, PaymentMethod Parsing & JDBC URL Builder
        total++;
        try {
            BillingService bs = new BillingService(null, null);
            Order order = new Order(1, 1);
            order.addItem(new OrderItem(1, null, "Starters", 1, 100.0));
            Bill bill = new Bill();
            bill.setBillNumber("BILL-NULLSAFE-01");
            bill.setOrderId(1);
            bill.setSubtotal(100.0);
            bill.setTaxPercentage(5.0);
            bill.setTaxAmount(5.0);
            bill.setFinalAmount(105.0);

            String receipt = bs.generateReceiptText(bill, order, null);
            assert receipt.contains("Item") : "Receipt must handle null item names gracefully";
            assert PaymentMethod.fromString(String.valueOf(PaymentMethod.CARD)) == PaymentMethod.CARD;
            assert DatabaseConfig.buildJdbcUrl("localhost", "3306", "restaurant_db")
                    .startsWith("jdbc:mysql://localhost:3306/restaurant_db?");

            System.out.println("[PASS] 18. Regression Checks: Null-safe receipt, enum parsing & JDBC URL builder");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 18. Regression Checks: " + t.getMessage());
        }

        // Test 19: AuthService User Registration & Login for New Users
        total++;
        try {
            AuthService auth = new AuthService(null);
            User newUser = auth.register("riya", "riya1234", "Riya Kapoor", "STAFF", "9876501234", "riya@dineease.com");
            assert newUser != null;
            assert auth.isLoggedIn();
            assert "riya".equals(auth.getCurrentUser().getUsername());
            assert "STAFF".equals(auth.getCurrentUser().getRole());

            // Logout and log back in with newly registered credentials
            auth.logout();
            assert !auth.isLoggedIn();
            User loggedBackIn = auth.login("riya", "riya1234");
            assert loggedBackIn != null : "Newly registered user must be able to log in";
            assert "Riya Kapoor".equals(loggedBackIn.getName());

            // Reject duplicate username
            boolean caughtDuplicate = false;
            try {
                auth.register("admin", "pass1234", "Duplicate Admin", "MANAGER", "", "");
            } catch (IllegalArgumentException e) {
                caughtDuplicate = true;
            }
            assert caughtDuplicate : "Duplicate username must be rejected";

            System.out.println("[PASS] 19. AuthService Registration: New users can register, log in, and duplicate usernames are blocked");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] 19. AuthService Registration: " + t.getMessage());
        }

        System.out.println("==================================================================");
        System.out.printf("RESULT: %d/%d TESTS PASSED SUCCESSFULLY!%n", passed, total);
        System.out.println("==================================================================");

        if (passed != total) {
            System.exit(1);
        }
    }
}
