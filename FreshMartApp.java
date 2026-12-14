import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class FreshMartApp {
    private static final Scanner SC = new Scanner(System.in);
    private static final Map<String, Product> INVENTORY = new LinkedHashMap<>();
    private static final Map<String, Customer> CUSTOMERS = new LinkedHashMap<>();
    private static final List<Order> ORDERS = new ArrayList<>();
    private static final Admin ADMIN = new Admin("admin", "admin123", "FreshMart Administrator");

    // Entry point: load demonstration products and display the main menu.
    public static void main(String[] args) {
        loadSampleProducts();
        System.out.println("========== FRESHMART GROCERY DELIVERY SYSTEM ==========");
        while (true) {
            System.out.println("\n1. Administrator Login\n2. Customer Registration\n3. Customer Login\n0. Exit");
            int choice = readInt("Select option: ");
            switch (choice) {
                case 1: adminLogin(); break;
                case 2: registerCustomer(); break;
                case 3: customerLogin(); break;
                case 0: System.out.println("Thank you for using FreshMart."); SC.close(); return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void loadSampleProducts() {
        INVENTORY.put("P001", new Product("P001", "Carrot", Product.Category.VEGETABLES, 500, 30));
        INVENTORY.put("P002", new Product("P002", "Potato", Product.Category.VEGETABLES, 450, 30));
        INVENTORY.put("P003", new Product("P003", "Apple", Product.Category.FRUITS, 1200, 25));
        INVENTORY.put("P004", new Product("P004", "Milk Powder", Product.Category.DAIRY, 1800, 20));
        INVENTORY.put("P005", new Product("P005", "Washing Powder", Product.Category.HOUSEHOLD_ESSENTIALS, 2200, 15));
    }

    private static void adminLogin() {
        System.out.println("\n--- Administrator Login ---");
        System.out.print("Username: "); String username = SC.nextLine().trim();
        System.out.print("Password: "); String password = SC.nextLine();
        if (ADMIN.getUsername().equals(username) && ADMIN.authenticate(password)) {
            System.out.println("Welcome, " + ADMIN.getFullName() + "!");
            adminMenu();
        } else System.out.println("Invalid administrator credentials. (Default: admin / admin123)");
    }

    // Displays administrator functions and routes each selection to its operation.
    private static void adminMenu() {
    while (true) {
        System.out.println("\n--- ADMIN MENU ---");
        System.out.println("1. Add Product\n2. Update Product\n3. Remove Product\n4. Update Stock");
        System.out.println("5. View All Inventory\n6. View Inventory by Category\n7. View / Update Orders\n0. Logout");

        int choice = readInt("Select option: ");

        try {
            switch (choice) {
                case 1:
                    addProduct();
                    break;

                case 2:
                    updateProduct();
                    break;

                case 3:
                    removeProduct();
                    break;

                case 4:
                    updateStock();
                    break;

                case 5:
                    ADMIN.viewInventory(INVENTORY, null);
                    break;

                case 6:
                    ADMIN.viewInventory(INVENTORY, chooseCategory());
                    break;

                case 7:
                    showAllOrders();
                    manageOrders();
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid option.");
            }

        } catch (RuntimeException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}

    private static void addProduct() {
        System.out.print("Product ID: "); String id = SC.nextLine().trim();
        System.out.print("Product name: "); String name = SC.nextLine().trim();
        Product.Category category = chooseCategory();
        double price = readDouble("Unit price (LKR): ");
        int stock = readInt("Stock quantity: ");
        ADMIN.addProduct(INVENTORY, new Product(id, name, category, price, stock));
        System.out.println("Product added.");
    }

    private static void updateProduct() {
        Product p = findProduct(prompt("Product ID: "));
        System.out.print("New product name: "); String name = SC.nextLine();
        Product.Category category = chooseCategory();
        double price = readDouble("New unit price: ");
        ADMIN.updateProduct(p, name, category, price);
        System.out.println("Product updated.");
    }

    private static void removeProduct() {
        ADMIN.removeProduct(INVENTORY, prompt("Product ID to remove: "));
        System.out.println("Product removed.");
    }

    private static void updateStock() {
        Product p = findProduct(prompt("Product ID: "));
        ADMIN.updateStock(p, readInt("New stock quantity: "));
        System.out.println("Stock updated. Status: " + p.getStockStatus());
    }

    private static void manageOrders() {
        if (ORDERS.isEmpty()) { System.out.println("No orders available."); return; }
        for (int i = 0; i < ORDERS.size(); i++) {
            Order o = ORDERS.get(i);
            System.out.println((i + 1) + ". " + o.getId() + " | " + o.getCustomer().getFullName()
                    + " | " + o.getStatus() + " | Delivery: " + o.getDeliveryDate());
        }
        String id = prompt("Enter order ID to update (or blank to return): ");
        if (id.isEmpty()) return;
        Order order = findOrder(id);
        System.out.println("1. Set Out for Delivery\n2. Set Delivered\n3. Cancel order");
        int action = readInt("Select action: ");
        if (action == 1) order.dispatch();
        else if (action == 2) order.markDelivered();
        else if (action == 3) order.cancel();
        else System.out.println("Invalid action.");
    }

    private static void registerCustomer() {
        try {
            System.out.println("\n--- Customer Registration ---");
            String username = prompt("Username: ");
            if (CUSTOMERS.containsKey(username)) throw new IllegalArgumentException("Username already exists.");
            String password = prompt("Password (minimum 6 characters): ");
            String nic = prompt("NIC: ");
            String name = prompt("Full name: ");
            String contact = prompt("Contact number: ");
            String address = prompt("Delivery address: ");
            String email = prompt("Email address: ");
            CUSTOMERS.put(username, new Customer(username, password, nic, name, contact, address, email));
            System.out.println("Registration successful.");
        } catch (RuntimeException ex) { System.out.println("Registration failed: " + ex.getMessage()); }
    }

    private static void customerLogin() {
        String username = prompt("Username: ");
        String password = prompt("Password: ");
        Customer customer = CUSTOMERS.get(username);
        if (customer != null && customer.authenticate(password)) {
            System.out.println("\nWelcome, " + customer.getFullName() + "!");
            customerMenu(customer);
        } else System.out.println("Invalid username or password.");
    }

    // Displays the functions available to the currently logged-in customer.
    private static void customerMenu(Customer customer) {
        while (true) {
            System.out.println("\n--- CUSTOMER MENU ---");
            System.out.println("1. Browse Products by Category\n2. Search Product\n3. Place Delivery Order");
            System.out.println("4. View Order History\n5. Cancel Order\n6. Update Account Details\n0. Logout");
            int choice = readInt("Select option: ");
            try {
                switch (choice) {
                    case 1: ADMIN.viewInventory(INVENTORY, chooseCategory()); break;
                    case 2: searchProduct(); break;
                    case 3: placeOrder(customer); break;
                    case 4: showHistory(customer); break;
                    case 5: cancelOrder(customer); break;
                    case 6: updateCustomer(customer); break;
                    case 0: return;
                    default: System.out.println("Invalid option.");
                }
            } catch (RuntimeException ex) { System.out.println("Error: " + ex.getMessage()); }
        }
    }

    private static void searchProduct() {
        String query = prompt("Enter product name or ID: ").toLowerCase();
        boolean found = false;
        for (Product p : INVENTORY.values()) {
            if (p.getId().toLowerCase().equals(query) || p.getName().toLowerCase().contains(query)) {
                System.out.println(p); found = true;
            }
        }
        if (!found) System.out.println("No matching product found.");
    }

    // Collect order details, validate them through the Builder, then reserve stock.
    private static void placeOrder(Customer customer) {
        System.out.println("\n--- Available Products ---");
        ADMIN.viewInventory(INVENTORY, null);
        Order.Builder builder = new Order.Builder().setCustomer(customer);
        while (true) {
            String id = prompt("Product ID (blank to finish): ");
            if (id.isEmpty()) break;
            Product product = findProduct(id);
            int quantity = readInt("Quantity: ");
            builder.addProduct(product, quantity);
        }
        LocalDate date;
        try { date = LocalDate.parse(prompt("Delivery date (YYYY-MM-DD): ")); }
        catch (Exception ex) { throw new IllegalArgumentException("Use date format YYYY-MM-DD."); }
        String slot = prompt("Delivery time slot (e.g. 10 AM - 12 PM): ");
        Order order = builder.setDeliveryDate(date).setTimeSlot(slot).build();

        // Validate and reserve stock only after the Builder successfully creates the order.
        for (Order.OrderItem item : order.getItems()) item.getProduct().reduceStock(item.getQuantity());
        order.addObserver(new Order.CustomerNotification(customer));
        customer.addOrder(order);
        ORDERS.add(order);
        order.addObserver(message -> { /* Additional observers can be registered here. */ });
        System.out.println("Order placed successfully. Order ID: " + order.getId());
        new Invoice(order).print();
    }

    private static void showHistory(Customer customer) {

    if (customer.getOrderHistory().isEmpty()) {
        System.out.println("No order history.");
        return;
    }

    System.out.println("\n========== CUSTOMER ORDER HISTORY ==========");

    for (Order order : customer.getOrderHistory()) {

        System.out.println("\n---------------------------------------------");
        System.out.println("Order ID       : " + order.getId());
        System.out.println("Order Status   : " + order.getStatus());
        System.out.println("Delivery Date  : " + order.getDeliveryDate());
        System.out.println("Delivery Time  : " + order.getTimeSlot());

        System.out.println("\nOrdered Products:");
        System.out.printf("%-22s %-10s %-12s%n",
                "Product Name", "Quantity", "Unit Price");

        System.out.println("---------------------------------------------");

        for (Order.OrderItem item : order.getItems()) {

            Product product = item.getProduct();

            System.out.printf("%-22s %-10d LKR %-10.2f%n",
                    product.getName(),
                    item.getQuantity(),
                    product.getUnitPrice());
        }

        System.out.println("---------------------------------------------");

        Invoice invoice = new Invoice(order);

        System.out.printf("Final Payment Amount : LKR %.2f%n",
                invoice.getFinalTotal());

        System.out.println("---------------------------------------------");
    }

    System.out.println("\n========== END OF ORDER HISTORY ============");
}
    private static void showAllOrders() {

    if (ORDERS.isEmpty()) {
        System.out.println("No orders available.");
        return;
    }

    System.out.println("\n========== ALL CUSTOMER ORDERS ==========");

    for (Order order : ORDERS) {

        System.out.println("\nCustomer: "
                + order.getCustomer().getFullName());

        System.out.println("Order ID: " + order.getId());
        System.out.println("Order Status: " + order.getStatus());
        System.out.println("Delivery Date: " + order.getDeliveryDate());
        System.out.println("Delivery Time: " + order.getTimeSlot());

        System.out.println("\nOrdered Products:");

        for (Order.OrderItem item : order.getItems()) {

            Product product = item.getProduct();

            System.out.println(
                    "Product: " + product.getName()
                    + " | Quantity: " + item.getQuantity()
                    + " | Unit Price: LKR "
                    + String.format("%.2f", product.getUnitPrice())
                    + " | Total: LKR "
                    + String.format("%.2f",
                            product.getUnitPrice() * item.getQuantity())
            );
        }

        Invoice invoice = new Invoice(order);

        System.out.printf("Final Payment Amount: LKR %.2f%n",
                invoice.getFinalTotal());

        System.out.println("--------------------------------------------");
    }
}

    private static void cancelOrder(Customer customer) {
        showHistory(customer);
        String id = prompt("Enter order ID to cancel: ");
        Order order = null;
        for (Order candidate : customer.getOrderHistory())
            if (candidate.getId().equalsIgnoreCase(id)) order = candidate;
        if (order == null) throw new IllegalArgumentException("Order not found.");
        order.cancel();
        System.out.println("Order cancelled. Reserved stock has been returned.");
    }

    private static void updateCustomer(Customer customer) {
        String contact = prompt("New contact number: ");
        String address = prompt("New delivery address: ");
        String email = prompt("New email address: ");
        customer.updateDetails(contact, address, email);
        System.out.println("Account details updated.");
    }

    private static Product findProduct(String id) {
        Product product = INVENTORY.get(id);
        if (product == null) throw new IllegalArgumentException("Product not found.");
        return product;
    }

    private static Order findOrder(String id) {
        for (Order order : ORDERS) if (order.getId().equalsIgnoreCase(id)) return order;
        throw new IllegalArgumentException("Order not found.");
    }

    private static Product.Category chooseCategory() {
        System.out.println("1. Vegetables\n2. Fruits\n3. Dairy\n4. Household Essentials");
        return Product.Category.fromNumber(readInt("Select category: "));
    }

    private static String prompt(String message) {
        System.out.print(message);
        return SC.nextLine().trim();
    }

    private static int readInt(String message) {
        while (true) {
            try { return Integer.parseInt(prompt(message)); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid whole number."); }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            try { return Double.parseDouble(prompt(message)); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid number."); }
        }
    }
}
