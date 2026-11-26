package entity;

import enums.ImeiStatus;

public class PhoneImei {
    private int id;
    private Phone phone;
    private String imeiCode;
    private String color;
    private ImeiStatus status;

    public PhoneImei() {}

    public PhoneImei(int id, Phone phone, String imeiCode, String color, ImeiStatus status) {
        this.id = id;
        this.phone = phone;
        this.imeiCode = imeiCode;
        this.color = color;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Phone getPhone() { return phone; }
    public void setPhone(Phone phone) { this.phone = phone; }

    public String getImeiCode() { return imeiCode; }
    public void setImeiCode(String imeiCode) { this.imeiCode = imeiCode; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public ImeiStatus getStatus() { return status; }
    public void setStatus(ImeiStatus status) { this.status = status; }

    @Override
    public String toString() {
        return imeiCode + (color == null || color.isEmpty() ? "" : " - " + color);
    }
}