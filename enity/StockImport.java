package entity;

import java.time.LocalDateTime;

public class StockImport {
    private int id;
    private LocalDateTime importDate;
    private Phone phone;
    private int quantity;
    private double importPrice;
    private String supplier;

    public StockImport() {}

    public StockImport(int id, LocalDateTime importDate, Phone phone, int quantity, double importPrice, String supplier) {
        this.id = id;
        this.importDate = importDate;
        this.phone = phone;
        this.quantity = quantity;
        this.importPrice = importPrice;
        this.supplier = supplier;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDateTime getImportDate() { return importDate; }
    public void setImportDate(LocalDateTime importDate) { this.importDate = importDate; }

    public Phone getPhone() { return phone; }
    public void setPhone(Phone phone) { this.phone = phone; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getImportPrice() { return importPrice; }
    public void setImportPrice(double importPrice) { this.importPrice = importPrice; }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }
}