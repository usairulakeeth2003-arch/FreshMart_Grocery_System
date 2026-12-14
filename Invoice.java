import java.util.EnumMap;
import java.util.Map;

/* Strategy and Decorator implementations are kept here because they are used only for billing. */
public class Invoice {
    public interface PricingStrategy {
        double deliveryFee();
        double discountRate();
        double taxRate();
        double minimumOrder();
    }
    public double getFinalTotal() {
    return finalTotal;
}

    private static class CategoryPricingStrategy implements PricingStrategy {
        private final Product.Category category;
        CategoryPricingStrategy(Product.Category category) { this.category = category; }
        public double deliveryFee() { return category.deliveryFee; }
        public double discountRate() { return category.discountRate; }
        public double taxRate() { return category.taxRate; }
        public double minimumOrder() { return category.minimumOrder; }
    }

    private static final Map<Product.Category, PricingStrategy> STRATEGIES =
            new EnumMap<>(Product.Category.class);
    static {
        for (Product.Category category : Product.Category.values())
            STRATEGIES.put(category, new CategoryPricingStrategy(category));
    }

    private final Order order;
    private final Map<Product.Category, Double> subtotals = new EnumMap<>(Product.Category.class);
    private final Map<Product.Category, Double> discounts = new EnumMap<>(Product.Category.class);
    private final Map<Product.Category, Double> taxes = new EnumMap<>(Product.Category.class);
    private final Map<Product.Category, Double> deliveryFees = new EnumMap<>(Product.Category.class);
    private double productTotal, discountTotal, taxTotal, deliveryTotal, finalTotal;

    public Invoice(Order order) {
        this.order = order;
        calculate();
    }

    /* Decorator pattern: each layer wraps the previous bill amount. */
    private interface Bill { double amount(); }

    private static class ProductTotal implements Bill {
        private final double value;
        ProductTotal(double value) { this.value = value; }
        public double amount() { return value; }
    }

    private abstract static class BillDecorator implements Bill {
        protected final Bill wrapped;
        BillDecorator(Bill wrapped) { this.wrapped = wrapped; }
    }

    private static class DiscountDecorator extends BillDecorator {
        private final double discount;
        DiscountDecorator(Bill bill, double discount) { super(bill); this.discount = discount; }
        public double amount() { return wrapped.amount() - discount; }
    }

    private static class DeliveryFeeDecorator extends BillDecorator {
        private final double fee;
        DeliveryFeeDecorator(Bill bill, double fee) { super(bill); this.fee = fee; }
        public double amount() { return wrapped.amount() + fee; }
    }

    private static class TaxDecorator extends BillDecorator {
        private final double tax;
        TaxDecorator(Bill bill, double tax) { super(bill); this.tax = tax; }
        public double amount() { return wrapped.amount() + tax; }
    }

    private void calculate() {
        for (Order.OrderItem item : order.getItems()) {
            Product.Category category = item.getProduct().getCategory();
            subtotals.put(category, subtotals.getOrDefault(category, 0.0)
                    + item.getProduct().getUnitPrice() * item.getQuantity());
        }
        for (double value : subtotals.values()) productTotal += value;

        boolean discountEligible = productTotal > 10000;
        Bill bill = new ProductTotal(productTotal);

        for (Map.Entry<Product.Category, Double> entry : subtotals.entrySet()) {
            PricingStrategy strategy = STRATEGIES.get(entry.getKey());
            double subtotal = entry.getValue();
            double discount = discountEligible ? subtotal * strategy.discountRate() : 0.0;
            double fee = strategy.deliveryFee();
            double tax = (subtotal - discount) * strategy.taxRate();

            discounts.put(entry.getKey(), discount);
            deliveryFees.put(entry.getKey(), fee);
            taxes.put(entry.getKey(), tax);
            discountTotal += discount;
            deliveryTotal += fee;
            taxTotal += tax;
        }

        // Required order: product total -> discount -> delivery fee -> tax.
        bill = new DiscountDecorator(bill, discountTotal);
        bill = new DeliveryFeeDecorator(bill, deliveryTotal);
        bill = new TaxDecorator(bill, taxTotal);
        finalTotal = bill.amount();
    }

    // Display the complete invoice with clear spacing between its sections.
    public void print() {
        System.out.println();
        System.out.println("================ FRESHMART INVOICE ================");
        System.out.println();
        System.out.println("Order ID: " + order.getId());
        System.out.println("Customer: " + order.getCustomer().getFullName());
        System.out.println("NIC: " + order.getCustomer().getNic());
        System.out.println("Delivery address: " + order.getCustomer().getDeliveryAddress());
        System.out.println("Delivery: " + order.getDeliveryDate() + " | " + order.getTimeSlot());
        System.out.println();
        System.out.println("----------------------------------------------------");
        System.out.printf("%-8s %-20s %-22s %8s %5s %10s%n", "ID", "Product", "Category", "Unit", "Qty", "Total");
        for (Order.OrderItem item : order.getItems()) {
            Product p = item.getProduct();
            System.out.printf("%-8s %-20s %-22s %8.2f %5d %10.2f%n",
                    p.getId(), p.getName(), p.getCategory(), p.getUnitPrice(),
                    item.getQuantity(), p.getUnitPrice() * item.getQuantity());
        }
        System.out.println("----------------------------------------------------");
        System.out.println();
        System.out.printf("Product total:       LKR %10.2f%n", productTotal);
        System.out.printf("Discount:           -LKR %10.2f%n", discountTotal);
        System.out.printf("Delivery fee:        LKR %10.2f%n", deliveryTotal);
        System.out.printf("Tax:                 LKR %10.2f%n", taxTotal);
        System.out.printf("FINAL PAYABLE:       LKR %10.2f%n", finalTotal);
        System.out.println("====================================================");
        System.out.println();
    }
}
