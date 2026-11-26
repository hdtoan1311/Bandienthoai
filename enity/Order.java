package entity;

import enums.OrderStatus;
import java.time.LocalDateTime;

public class Order {
    private int id;
    private LocalDateTime orderDate;
    private Customer customer;
    private OrderStatus status;
    private double totalAmount;

    public Order() {}

    public Order(int id, LocalDateTime orderDate, Customer customer, OrderStatus status, double totalAmount) {
        this.id = id;
        this.orderDate = orderDate;
        this.customer = customer;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
}