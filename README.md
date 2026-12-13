# DineEase – Restaurant Management System

A desktop application engineered with **Core Java**, **Object-Oriented Programming (OOP)**, **Data Structures & Algorithms (DSA)**, **JDBC**, **MySQL**, and **Java Swing**.

Designed specifically as a college-level academic project suitable for second-year computer science students to understand, run, and confidently explain during viva and project evaluations.

---

## 1. Project Overview & Features

The system streamlines day-to-day restaurant front-of-house operations:

- **Staff Login & Session Management:** Dedicated `Login` button in the sidebar and Dashboard header opening a modern Staff Login dialog (`admin / admin123`, `cashier / cashier123`, `staff / staff123`), backed by the MySQL `users` table via JDBC (`UserDAO`).
- **Dashboard:** Real-time visibility into total tables, available tables, occupied tables, active food items, active orders, and today's total settled revenue.
- **Table Management:** Visual floor plan showing available vs. occupied tables with color coding, seating capacity, section locations, allocation to guests (with strict collision prevention), and table release.
- **Menu Management:** Complete food catalog with categorized items, pricing, live search, and sorting powered by Divide-and-Conquer Merge Sort.
- **Order Processing:** Dine-in order building with table allocation, multiple items, real-time running subtotal calculations, kitchen status progression, and an **Undo Stack** for reversing modifications.
- **Billing & Invoicing:** Automated calculations:
  $$\text{Subtotal} = \sum (\text{item price} \times \text{quantity})$$
  $$\text{Tax} = \text{Configurable GST (5\%, 12\%, 18\%) via TaxCalculator}$$
  $$\text{Discount} = \text{Percentage or Flat Discount via Polymorphic Discount Strategies}$$
  $$\text{Final Payable Amount} = \text{Subtotal} + \text{Tax} - \text{Discount}$$
- **Transaction-Safe Payments:** Settle via Cash, UPI, or Card. Uses JDBC ACID transactions (`setAutoCommit(false)`, `commit()`, `rollback()`) to ensure the bill is marked as `PAID`, order marked as `COMPLETED`, and the table is automatically released back to `AVAILABLE` atomically.
- **Receipt Printing & Export:** Professional restaurant receipts that can be printed directly to physical printers or saved as text files.
- **Payment History:** Searchable audit trail of past transactions and re-printable receipts.

---

## 2. Architecture & Package Structure

```
d:\PROJECT\
│
├── database.sql                  # MySQL database schema, constraints & sample starter data
├── db_config.properties          # Database host, port, db name, and user credentials
├── build.bat / build.ps1         # Turnkey compilation scripts
├── run.bat / run.ps1             # Turnkey launch scripts
├── README.md                     # Complete project documentation & viva explanation guide
│
├── .vscode/                      # VS Code integration (F5 single-click launch & classpath)
│   ├── launch.json
│   └── settings.json
│
├── lib/                          # External libraries
│   └── mysql-connector-j-8.3.0.jar # Official MySQL JDBC 8.3 Driver
│
├── bin/                          # Compiled bytecode .class files
│
└── src/                          # Application source code
    ├── Main.java                 # Standard entry point
    ├── RestaurantManagement.java # UI launcher & Look-and-Feel configuration
    ├── TestSuite.java            # Automated 16-point unit & integration verification suite
    │
    ├── database/                 # Database Connectivity & Configuration
    │   ├── DatabaseConfig.java       # Properties loader/saver for connection settings
    │   └── DatabaseConnection.java   # Singleton JDBC connection manager
    │
    ├── model/                    # OOP Domain Models & Hierarchies
    │   ├── Person.java               # [Abstraction] Abstract base person entity
    │   ├── Customer.java             # [Inheritance] Dining customer entity
    │   ├── User.java                 # [Inheritance] Staff login user entity (Manager/Cashier/Staff)
    │   ├── Table.java                # Dining table model with validation
    │   ├── MenuItem.java             # Menu dish model implementing Comparable
    │   ├── OrderItem.java            # Line item with price & subtotal
    │   ├── OrderOperations.java      # [Abstraction] Interface for order actions
    │   ├── Order.java                # [DSA] Implements OrderOperations; contains ArrayList<OrderItem>
    │   ├── Discount.java             # [Abstraction & Polymorphism] Abstract discount strategy
    │   ├── PercentageDiscount.java   # [Inheritance & Polymorphism] Concrete percentage discount
    │   ├── FlatDiscount.java         # [Inheritance & Polymorphism] Concrete flat amount discount
    │   ├── NoDiscount.java           # [Polymorphism] Null-object discount implementation
    │   ├── TaxCalculator.java        # [Abstraction & Overloading] Interface for tax calculation
    │   ├── DefaultTaxCalculator.java # [Polymorphism] Overridden & overloaded GST calculator
    │   ├── Billable.java             # [Abstraction] Interface for billable entities
    │   ├── Bill.java                 # Bill calculation model implementing Billable
    │   ├── Payment.java              # Financial payment model
    │   ├── TableStatus.java          # Enum: AVAILABLE, OCCUPIED
    │   ├── OrderStatus.java          # Enum: PENDING, PREPARING, COMPLETED, CANCELLED
    │   ├── BillStatus.java           # Enum: PENDING, PAID, CANCELLED
    │   ├── PaymentMethod.java        # Enum: CASH, UPI, CARD
    │   └── PaymentStatus.java        # Enum: PENDING, PAID
    │
    ├── dao/                      # JDBC Data Access Layer (CRUD & PreparedStatement)
    │   ├── TableDAO.java             # Table queries, availability checks, counts
    │   ├── MenuItemDAO.java          # Menu item queries, categories, filters
    │   ├── CustomerDAO.java          # Customer lookup and registration
    │   ├── UserDAO.java              # Staff login authentication & user table management
    │   ├── OrderDAO.java             # Order creation, line items batch insertion
    │   ├── BillDAO.java              # Bill generation, lookup, revenue aggregation
    │   └── PaymentDAO.java           # [ACID Transactions] Atomic payment, bill & table update
    │
    ├── service/                  # Business Logic Layer
    │   ├── AuthService.java          # Staff login, credential validation & session state
    │   ├── TableService.java         # Table allocation rules & occupied-check validation
    │   ├── MenuService.java          # [DSA] In-memory HashMap cache, sorting & search integration
    │   ├── OrderService.java         # [DSA] Order lifecycle & Stack-based undo management
    │   └── BillingService.java       # Pricing calculations, receipt text generator
    │
    ├── utils/                    # Data Structures & Utility Algorithms
    │   ├── OrderActionStack.java     # [DSA] Custom LIFO Stack for undoing order edits
    │   ├── MenuSorter.java           # [DSA] Merge Sort (O(N log N)) for ascending/descending prices
    │   ├── MenuSearcher.java         # [DSA] Binary Search (O(log N)) and substring searching
    │   ├── ValidationUtils.java      # Input validation (positive numbers, email, phone)
    │   └── AppConstants.java         # Color palette, themes, styling constants
    │
    └── ui/                       # Modern Java Swing Graphical User Interface
        ├── UIUtils.java              # Standard button styling, card panels, table renderers
        ├── LoginDialog.java          # Staff authentication modal with Login button & validation
        ├── MainFrame.java            # Navy sidebar navigation & CardLayout controller
        ├── DashboardPanel.java       # Metric cards & active orders overview
        ├── TableManagementPanel.java # Floor plan grid & table allocation dialogs
        ├── MenuManagementPanel.java  # Menu catalog, search, Merge Sort controls & editor
        ├── OrderManagementPanel.java # Order builder, item modifier, Stack Undo button
        ├── BillingPanel.java         # Dynamic tax/discount selector & transaction modal
        ├── PaymentHistoryPanel.java  # Historical payments table & revenue metrics
        └── ReceiptDialog.java        # Printable official receipt preview & file saver
```

---

## 3. Computer Science Academic & Viva Concepts Guide

Examiners frequently ask questions on **OOP**, **DSA**, and **Database Transactions**. Use the explanations below during your presentation and viva.

### A. The 4 Pillars of OOP

| OOP Pillar | How It Is Implemented in This System | Exact Source Files |
| :--- | :--- | :--- |
| **Encapsulation** | All entity fields are declared `private`. Access is guarded via `public` getters/setters with validation (e.g. rejecting negative prices, negative quantities, or invalid capacities). | `Table.java`, `MenuItem.java`, `OrderItem.java`, `Bill.java` |
| **Inheritance** | `Customer` inherits shared attributes (`id`, `name`, `phone`, `email`) from the base `Person` class. `PercentageDiscount` and `FlatDiscount` inherit from `Discount`. | `Person.java` $\rightarrow$ `Customer.java`<br>`Discount.java` $\rightarrow$ `PercentageDiscount.java`, `FlatDiscount.java` |
| **Polymorphism** | **Method Overriding:** Subclasses provide specialized implementations of abstract methods (`calculateDiscount(double subtotal)` behaves differently for Percentage vs Flat).<br>**Method Overloading:** `TaxCalculator.calculateTax(double subtotal)` vs `TaxCalculator.calculateTax(double subtotal, double customRate)`. | `Discount.java`<br>`PercentageDiscount.java`<br>`FlatDiscount.java`<br>`TaxCalculator.java`<br>`DefaultTaxCalculator.java` |
| **Abstraction** | System behaviors are abstracted into interfaces (`OrderOperations`, `Billable`, `TaxCalculator`) and abstract classes (`Person`, `Discount`) hiding implementation details from the caller. | `OrderOperations.java`<br>`Billable.java`<br>`TaxCalculator.java`<br>`Person.java`<br>`Discount.java` |

---

### B. Data Structures and Algorithms (DSA)

| Data Structure / Algorithm | Practical Purpose in This System | Time / Space Complexity | Exact Source File |
| :--- | :--- | :--- | :--- |
| **ArrayList** | Maintains dynamic collections of order items (`List<OrderItem>`) and active orders where the size changes dynamically as dishes are added or removed. | Access: $O(1)$<br>Append: Amortized $O(1)$ | `Order.java` |
| **HashMap** | In-memory cache (`Map<Integer, MenuItem>`) in `MenuService` providing instant lookup of food items by ID without hitting the database repeatedly. | Average Search: $O(1)$<br>Insert: $O(1)$ | `MenuService.java` |
| **Stack (LIFO)** | **Undo Mechanism for Orders:** Every time an item is added, removed, or quantity altered, an `OrderAction` is pushed onto the stack. When the staff clicks "Undo Last Action", the last modification is popped and its inverse is applied. | Push: $O(1)$<br>Pop: $O(1)$ | `OrderActionStack.java`<br>`OrderService.java` |
| **Merge Sort** | Custom Divide-and-Conquer sorting algorithm to sort food items by price (ascending or descending) and alphabetically by name. | Time: $O(N \log N)$<br>Space: $O(N)$ (stable) | `MenuSorter.java` |
| **Binary Search** | Fast lookup of dishes by target price in an array sorted by price. | Time: $O(\log N)$<br>Space: $O(1)$ | `MenuSearcher.java` |

---

### C. JDBC & Database Transaction Safety (ACID)

One of the project's critical requirements is **Transaction Safety for Billing**:

> *"Billing must be transaction-safe. Do not mark a bill as paid or release a table if the payment transaction fails."*

Implemented in `PaymentDAO.java` (`processPaymentTransaction`):

1. **Disable Auto-Commit:** `conn.setAutoCommit(false);`
2. **Execute Multi-Step Atomic Operations:**
   - Step 1: Insert payment record into `payments`.
   - Step 2: Update `bills` setting `bill_status = 'PAID'`.
   - Step 3: Update `orders` setting `order_status = 'COMPLETED'`.
   - Step 4: Update `restaurant_tables` setting `status = 'AVAILABLE'` (releases table).
3. **Commit:** `conn.commit();` (All steps succeed together).
4. **Rollback on Error:** If any SQL exception occurs at any step, `conn.rollback();` is invoked in the `catch` block so the database remains in a consistent state.
5. **Restore Auto-Commit:** `conn.setAutoCommit(true);` in the `finally` block.

---

## 4. Setup & Running Instructions

### Step 1: Import Database in MySQL

1. Open **MySQL Workbench** or your terminal/command prompt.
2. Connect to your local MySQL Server (`localhost:3306`).
3. Run the SQL script from `database.sql`:
   - In MySQL Workbench: `File -> Open SQL Script -> Select database.sql -> Execute (Lightning icon)`.
   - Or in MySQL CLI:
     ```bash
     mysql -u root -p < database.sql
     ```
4. This creates the database `restaurant_db` and tables with realistic starter sample data (tables, starters, main courses, breads, desserts, beverages, starter customers, and sample transactions).

---

### Step 2: Configure Database Credentials

The application uses `db_config.properties` in the project root:

```properties
db.host=localhost
db.port=3306
db.name=restaurant_db
db.user=root
db.password=root
```

- Change `db.password` to match your local MySQL root password (e.g., blank or your custom password).
- *Alternatively, you can also change credentials directly inside the application GUI via the "Database Settings" button at the bottom of the sidebar.*

---

### Step 3: Run the Application

#### Option A: Running from VS Code (Recommended)
1. Open the folder `d:\PROJECT` in **VS Code**.
2. Make sure the **Extension Pack for Java** is installed in VS Code.
3. Open `src/Main.java`.
4. Press **F5** (or click the **Run** button above the `main` method).
5. The graphical user interface will launch immediately.

#### Option B: Running with Turnkey Scripts
- **Windows Command Prompt:** Double-click or run `run.bat` (or run `build.bat` followed by `run.bat`).
- **PowerShell:** Run `./run.ps1` (or `./build.ps1` followed by `./run.ps1`).

#### Option C: Manual Command Line
```powershell
# 1. Compile all Java files into bin directory
javac -encoding UTF-8 -cp "lib/mysql-connector-j-8.3.0.jar;src" -d bin src/model/*.java src/dao/*.java src/service/*.java src/database/*.java src/utils/*.java src/ui/*.java src/*.java

# 2. Run the application
java -cp "bin;lib/mysql-connector-j-8.3.0.jar" Main
```

---

## 5. Running the Automated Verification Suite

To verify all OOP calculations, DSA algorithms, and business logic without needing an active MySQL server:

```powershell
java -ea -cp "bin;lib/mysql-connector-j-8.3.0.jar" TestSuite
```

Output:
```
==================================================================
RUNNING DINEEASE RESTAURANT SYSTEM AUTOMATED VERIFICATION SUITE
==================================================================
[PASS] 1. OOP Encapsulation: Private fields, validation guards for prices and names
[PASS] 2. OOP Inheritance: Customer extends Person, Discounts extend Discount base
[PASS] 3. OOP Polymorphism: Method Overriding (Discounts) & Method Overloading (TaxCalculator)
[PASS] 4. OOP Abstraction: OrderOperations and Billable contracts implemented cleanly
[PASS] 5. DSA ArrayList: Dynamic item collection and automatic running total recalculation
[PASS] 6. DSA HashMap: O(1) in-memory item lookup and caching
[PASS] 7. DSA Stack: Strict LIFO push/pop for order modification undo operations
[PASS] 8. DSA Merge Sort: O(N log N) sorting by price (asc/desc) and name
[PASS] 9. DSA Binary Search: O(log N) price lookup and keyword searching
[PASS] 10. Table Management: Status tracking (AVAILABLE/OCCUPIED) and capacity validation
[PASS] 11. Order Lifecycle: Quantity updates, item combining, and 0-qty auto removal
[PASS] 12. Billing Calculation: Precise Subtotal + Tax - Discount = Final Amount
[PASS] 13. Receipt Generator: Formatted official receipt with DineEase branding and line items
[PASS] 14. Validation Utilities: Comprehensive checks for numbers, text, phone and email
[PASS] 15. User Model OOP: Person -> User inheritance, roles, and validation
[PASS] 16. AuthService: Staff login, credential validation, and logout lifecycle
==================================================================
RESULT: 16/16 TESTS PASSED SUCCESSFULLY!
==================================================================
```

---

## 6. How to Test Each Module During Viva Demonstration

1. **Dashboard:**
   - Observe the 6 metric cards (Total Tables, Available Tables, Occupied Tables, Menu Items, Active Orders, Today's Revenue).
2. **Table Management:**
   - Look at the floor plan grid with green (Available) and red (Occupied) badges.
   - Click "+ Add Table" to create a new table (e.g., Table 9, 4 seats, "Patio").
   - Select an available table and click "Allocate Selected Table". Notice status changes to OCCUPIED.
   - Try allocating that same occupied table again: notice the safety check displays an error message preventing double-allocation.
3. **Menu Catalog:**
   - Try the **Sort (DSA)** dropdown: select "Price: Low to High (Merge Sort)" or "Price: High to Low (Merge Sort)". Notice dishes reorder dynamically using the Merge Sort algorithm.
   - Use the Search box to test real-time keyword filtering.
   - Click "+ Add Menu Item" to add a new dish (with negative price validation).
4. **Order Processing:**
   - Choose a table from the dropdown and type customer details.
   - Pick dishes (e.g. Paneer Tikka, Butter Naan), set quantity, and click "Add to Order".
   - Notice the running total updates in real time.
   - Click **"Undo Last Action (DSA Stack)"** to demonstrate LIFO stack unwinding.
   - Click "Save / Place Order" to persist to MySQL.
   - Click "Proceed to Billing".
5. **Billing & Invoicing:**
   - Observe the bill breakdown: Subtotal, Tax (GST 5%/12%/18%), and Discount (Percentage or Flat).
   - Click "Confirm Payment & Release Table".
   - Choose Payment Mode (Cash, UPI, Card), enter transaction reference, and confirm.
   - Notice that the table is **automatically released to AVAILABLE** and the Printable Receipt Dialog pops up.
   - Click "Print Receipt" (opens print dialog) or "Save As File" (saves receipt `.txt` file).
6. **Payment History:**
   - View the settled payment records, revenue totals, and re-print receipts.

---

## 7. Technology Stack Summary

- **Language:** Java 17+ (Compatible with Java 8 through Java 26)
- **GUI Toolkit:** Java Swing & AWT (Modern flat styling, custom card components, responsive layouts)
- **Persistence:** JDBC (Java Database Connectivity) with PreparedStatement & Connection Pooling
- **RDBMS:** MySQL 8.0+
- **Build & Dependency:** Self-contained (No Maven/Gradle installation required; JDBC driver included in `/lib`)
