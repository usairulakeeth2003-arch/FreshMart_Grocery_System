import java.util.Map;

public class Admin extends User {

    public Admin(String username, String password, String fullName) {
        super(username, password, fullName, "", "");
    }

    public void addProduct(Map<String, Product> inventory, Product product) {
        if (inventory.containsKey(product.getId())) {
            throw new IllegalArgumentException("Product ID already exists.");
        }
        inventory.put(product.getId(), product);
    }

    public void updateProduct(Product product, String name,
                              Product.Category category, double price) {
        product.update(name, category, price);
    }

    public void removeProduct(Map<String, Product> inventory, String id) {
        if (inventory.remove(id) == null) {
            throw new IllegalArgumentException("Product not found.");
        }
    }

    public void updateStock(Product product, int quantity) {
        product.setQuantity(quantity);
    }

    public void viewInventory(Map<String, Product> inventory,
                              Product.Category category) {
        boolean found = false;

        for (Product product : inventory.values()) {
            if (category == null || product.getCategory() == category) {
                System.out.println(product);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No products found.");
        }
    }
}
