import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Order {
    public static class OrderItem {
        private final Product product;
        private final int quantity;
        OrderItem(Product product, int quantity) { this.product = product; this.quantity = quantity; }
        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
    }

    /* Observer pattern: observers are notified whenever the order state changes. */
    public interface OrderObserver { void update(String message); }

    public static class CustomerNotification implements OrderObserver {
        private final Customer customer;
        CustomerNotification(Customer customer) { this.customer = customer; }
        public void update(String message) {
            System.out.println();
            System.out.println("[NOTIFICATION for " + customer.getFullName() + "] " + message);
        }
    }

    /* State pattern: each state decides which transitions are allowed. */
    public interface OrderState {
        String name();
        OrderState dispatch();
        OrderState deliver();
        OrderState cancel();
    }

    private static class PlacedState implements OrderState {
        public String name() { return "Placed"; }
        public OrderState dispatch() { return new OutForDeliveryState(); }
        public OrderState deliver() { throw new IllegalStateException("An order must go Out for Delivery first."); }
        public OrderState cancel() { return new CancelledState(); }
    }
    private static class OutForDeliveryState implements OrderState {
        public String name() { return "Out for Delivery"; }
        public OrderState dispatch() { throw new IllegalStateException("Order is already Out for Delivery."); }
        public OrderState deliver() { return new DeliveredState(); }
        public OrderState cancel() { throw new IllegalStateException("Cannot cancel an order Out for Delivery."); }
    }
    private static class DeliveredState implements OrderState {
        public String name() { return "Delivered"; }
        public OrderState dispatch() { throw new IllegalStateException("Order is already delivered."); }
        public OrderState deliver() { throw new IllegalStateException("Order is already delivered."); }
        public OrderState cancel() { throw new IllegalStateException("Delivered orders cannot be cancelled."); }
    }
    private static class CancelledState implements OrderState {
        public String name() { return "Cancelled"; }
        public OrderState dispatch() { throw new IllegalStateException("Cancelled order cannot be dispatched."); }
        public OrderState deliver() { throw new IllegalStateException("Cancelled order cannot be delivered."); }
        public OrderState cancel() { throw new IllegalStateException("Order is already cancelled."); }
    }

    private final String id = "FM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    private final Customer customer;
    private final List<OrderItem> items;
    private final LocalDate deliveryDate;
    private final String timeSlot;
    private final List<OrderObserver> observers = new ArrayList<>();
    private OrderState state = new PlacedState();

    private Order(Builder builder) {
        customer = builder.customer;
        items = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : builder.items.entrySet())
            items.add(new OrderItem(entry.getKey(), entry.getValue()));
        deliveryDate = builder.deliveryDate;
        timeSlot = builder.timeSlot;
    }

    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public String getTimeSlot() { return timeSlot; }
    public String getStatus() { return state.name(); }

    public void addObserver(OrderObserver observer) { observers.add(observer); }
    private void notifyObservers(String message) {
        for (OrderObserver observer : observers) observer.update(message);
    }

    private void changeState(OrderState next) {
        state = next;
        notifyObservers("Order " + id + " status changed to " + state.name() + ".");
    }

    public void dispatch() { changeState(state.dispatch()); }
    public void markDelivered() { changeState(state.deliver()); }

    public void cancel() {
        changeState(state.cancel());
        for (OrderItem item : items) {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
        }
    }

    /* Builder pattern: step-by-step construction with validation in build(). */
    public static class Builder {
        private Customer customer;
        private final Map<Product, Integer> items = new LinkedHashMap<>();
        private LocalDate deliveryDate;
        private String timeSlot;

        public Builder setCustomer(Customer customer) { this.customer = customer; return this; }
        public Builder addProduct(Product product, int quantity) {
            if (product == null || quantity <= 0) throw new IllegalArgumentException("Select a product and a positive quantity.");
            items.put(product, items.getOrDefault(product, 0) + quantity);
            return this;
        }
        public Builder setDeliveryDate(LocalDate date) { deliveryDate = date; return this; }
        public Builder setTimeSlot(String slot) { timeSlot = slot; return this; }

        public Order build() {
            if (customer == null) throw new IllegalArgumentException("Customer is required.");
            if (items.isEmpty()) throw new IllegalArgumentException("An order must contain at least one product.");
            if (deliveryDate == null || !deliveryDate.isAfter(LocalDate.now()))
                throw new IllegalArgumentException("Same-day delivery is not allowed. Select a future date.");
            if (timeSlot == null || timeSlot.trim().isEmpty()) throw new IllegalArgumentException("Delivery time slot is required.");

            Map<Product.Category, Double> categoryTotals = new java.util.EnumMap<>(Product.Category.class);
            for (Map.Entry<Product, Integer> entry : items.entrySet()) {
                Product product = entry.getKey();
                if (product.getStockStatus() != Product.StockStatus.IN_STOCK)
                    throw new IllegalArgumentException(product.getName() + " is not In Stock.");
                if (entry.getValue() > product.getQuantity())
                    throw new IllegalArgumentException("Insufficient quantity for " + product.getName());
                Product.Category category = product.getCategory();
                categoryTotals.put(category, categoryTotals.getOrDefault(category, 0.0)
                        + product.getUnitPrice() * entry.getValue());
            }
            for (Map.Entry<Product.Category, Double> entry : categoryTotals.entrySet()) {
                if (entry.getValue() < entry.getKey().minimumOrder)
                    throw new IllegalArgumentException(entry.getKey() + " minimum order is LKR "
                            + String.format("%.2f", entry.getKey().minimumOrder) + ".");
            }
            return new Order(this);
        }
    }
}
