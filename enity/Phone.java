package entity;

public class Phone {
    private int id;
    private String name;
    private Brand brand;
    private String specs;
    private double price;
    private int stockQuantity;

    public Phone() {}

    public Phone(int id, String name, Brand brand, String specs, double price, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.specs = specs;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }

    public String getSpecs() { return specs; }
    public void setSpecs(String specs) { this.specs = specs; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    @Override
    public String toString() {
        return name + " (" + String.format("%,.0f", price) + " VNĐ)";
    }
}