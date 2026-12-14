import java.util.Objects;

public class Product {
    public enum Category {
        VEGETABLES(300, 2000, 0.05, 0.05),
        FRUITS(350, 2500, 0.05, 0.05),
        DAIRY(400, 3000, 0.08, 0.08),
        HOUSEHOLD_ESSENTIALS(500, 4000, 0.10, 0.10);

        public final double deliveryFee;
        public final double minimumOrder;
        public final double discountRate;
        public final double taxRate;

        Category(double fee, double minimum, double discount, double tax) {
            deliveryFee = fee;
            minimumOrder = minimum;
            discountRate = discount;
            taxRate = tax;
        }

        public static Category fromNumber(int number) {
            Category[] values = values();
            if (number < 1 || number > values.length) throw new IllegalArgumentException("Invalid category.");
            return values[number - 1];
        }
    }

    public enum StockStatus { IN_STOCK, LOW_STOCK, OUT_OF_STOCK }

    private final String id;
    private String name;
    private Category category;
    private double unitPrice;
    private int quantity;

    public Product(String id, String name, Category category, double unitPrice, int quantity) {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Product ID and name are required.");
        if (unitPrice <= 0 || quantity < 0) throw new IllegalArgumentException("Invalid price or quantity.");
        this.id = id.trim();
        this.name = name.trim();
        this.category = Objects.requireNonNull(category);
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }

    public StockStatus getStockStatus() {
        if (quantity == 0) return StockStatus.OUT_OF_STOCK;
        return quantity < 10 ? StockStatus.LOW_STOCK : StockStatus.IN_STOCK;
    }

    public void update(String name, Category category, double price) {
        if (name == null || name.trim().isEmpty() || price <= 0) throw new IllegalArgumentException("Invalid product details.");
        this.name = name.trim();
        this.category = Objects.requireNonNull(category);
        this.unitPrice = price;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        this.quantity = quantity;
    }

    public void reduceStock(int amount) {
        if (amount <= 0 || amount > quantity) throw new IllegalArgumentException("Insufficient stock.");
        quantity -= amount;
    }

    @Override
    public String toString() {
        return String.format("%-8s %-22s %-23s LKR %8.2f  Qty: %-4d Status: %s",
                id, name, category, unitPrice, quantity, getStockStatus());
    }
}
