import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer extends User {
    private final String nic;
    private String deliveryAddress;
    private final List<Order> orderHistory = new ArrayList<>();

    public Customer(String username, String password, String nic, String fullName,
                    String contactNumber, String deliveryAddress, String email) {
        super(username, password, fullName, contactNumber, email);
        if (nic == null || nic.trim().isEmpty() || deliveryAddress == null || deliveryAddress.trim().isEmpty())
            throw new IllegalArgumentException("NIC and delivery address are required.");
        this.nic = nic.trim();
        this.deliveryAddress = deliveryAddress.trim();
    }

    public String getNic() { return nic; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void updateDetails(String contact, String address, String email) {
        if (address == null || address.trim().isEmpty()) throw new IllegalArgumentException("Address is required.");
        this.contactNumber = contact == null ? "" : contact.trim();
        this.deliveryAddress = address.trim();
        this.email = email == null ? "" : email.trim();
    }
    public void addOrder(Order order) { orderHistory.add(order); }
    public List<Order> getOrderHistory() { return Collections.unmodifiableList(orderHistory); }
}
