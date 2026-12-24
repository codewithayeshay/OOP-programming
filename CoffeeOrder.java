
import java.io.Serializable;

public class CoffeeOrder implements Serializable, Comparable<CoffeeOrder> {

    private static final long serialVersionUID = 1L;

    private int orderId;
    private String customerName;
    private String registrationNo;
    private String itemName;
    private double unitPrice;
    private int quantity;

    public CoffeeOrder(int orderId, String customerName,
                       String registrationNo, String itemName,
                       double unitPrice, int quantity) {

        this.orderId = orderId;
        this.customerName = customerName;
        this.registrationNo = registrationNo;
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public int getID() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public String getItemName() {
        return itemName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    // UPDATE
    public void updateOrder(String itemName,
                            double unitPrice, int quantity) {

        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    // Calculate subtotal
    public double calPrice() {
        return unitPrice * quantity;
    }

    // Calculate discount
    public double calDiscount() {

        if (calPrice() >= 2000) {
            return calPrice() * 0.10;
        }

        return 0.0;
    }

    // Calculate final bill
    public double calTotal() {
        return calPrice() - calDiscount();
    }

    // COMPARABLE: Sort by final bill
    @Override
    public int compareTo(CoffeeOrder other) {

        return Double.compare(
                this.calTotal(),
                other.calTotal()
        );
    }

    @Override
    public String toString() {

        return "Order ID: " + orderId +
                "\nCustomer: " + customerName +
                "\nRegistration No: " + registrationNo +
                "\nItem: " + itemName +
                "\nUnit Price: Rs. " + unitPrice +
                "\nQuantity: " + quantity +
                "\nSubtotal: Rs. " + calPrice() +
                "\nDiscount: Rs. " + calDiscount() +
                "\nFinal Bill: Rs. " + calTotal();
    }
}
