package entity;

public class OrderItem {
    private int id;
    private int orderId;
    private Phone phone;
    private String imei;
    private int quantity;
    private double unitPrice;

    public OrderItem() {}

    public OrderItem(int id, int orderId, Phone phone, String imei, int quantity, double unitPrice) {
        this.id = id;
        this.orderId = orderId;
        this.phone = phone;
        this.imei = imei;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public Phone getPhone() { return phone; }
    public void setPhone(Phone phone) { this.phone = phone; }

    public String getImei() { return imei; }
    public void setImei(String imei) { this.imei = imei; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}