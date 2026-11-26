package com.phonestore.controller;

import com.phonestore.MainApp;
import entity.User;
import enums.Role;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DashboardController {
    @FXML private Label greeting;
    @FXML private Label roleLabel;

    // Các nút chỉ dành cho Admin
    @FXML private Button brandBtn;
    @FXML private Button phoneBtn;
    @FXML private Button imeiBtn;
    @FXML private Button inventoryBtn;
    @FXML private Button customerBtn;

    private User currentUser;

    public void setUser(User user) {
        currentUser = user;
        boolean admin = user.getRole() == Role.ADMIN;
        greeting.setText("Xin chào, " + user.getUsername());
        roleLabel.setText("Vai trò: " + user.getRole().name());

        // Ẩn các nút quản trị nếu là khách hàng
        brandBtn.setVisible(admin);
        brandBtn.setManaged(admin);
        phoneBtn.setVisible(admin);
        phoneBtn.setManaged(admin);
        imeiBtn.setVisible(admin);
        imeiBtn.setManaged(admin);
        inventoryBtn.setVisible(admin);
        inventoryBtn.setManaged(admin);
        customerBtn.setVisible(admin);
        customerBtn.setManaged(admin);
    }

    @FXML private void openBrands()      { navigate("/com/phonestore/view/brands.fxml", "Quản lý Hãng sản xuất"); }
    @FXML private void openPhones()      { navigate("/com/phonestore/view/phones.fxml", "Quản lý Điện thoại"); }
    @FXML private void openImeis()       { navigate("/com/phonestore/view/imeis.fxml", "Quản lý IMEI"); }
    @FXML private void openInventory()   { navigate("/com/phonestore/view/inventory.fxml", "Quản lý Kho hàng"); }
    @FXML private void openCustomers()   { navigate("/com/phonestore/view/customers.fxml", "Quản lý Khách hàng"); }
    @FXML private void openCreateOrder() { navigate("/com/phonestore/view/create_order.fxml", "Bán hàng / Tạo đơn"); }
    @FXML private void openOrders()      { navigate("/com/phonestore/view/orders.fxml", "Quản lý Đơn hàng"); }

    @FXML
    private void logout() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/phonestore/view/login.fxml"));
            Scene scene = new Scene(loader.load(), 500, 400);
            scene.getStylesheets().add(MainApp.class.getResource("/com/phonestore/css/style.css").toExternalForm());
            Stage stage = (Stage) greeting.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Phone Store - Đăng nhập");
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    private void navigate(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
            Scene scene = new Scene(loader.load(), 1100, 700);
            scene.getStylesheets().add(MainApp.class.getResource("/com/phonestore/css/style.css").toExternalForm());

            Object controller = loader.getController();
            if (controller instanceof OrdersController c) c.setUser(currentUser);
            else if (controller instanceof PhoneController c) c.setUser(currentUser);
            else if (controller instanceof BrandController c) c.setUser(currentUser);
            else if (controller instanceof ImeiController c) c.setUser(currentUser);
            else if (controller instanceof InventoryController c) c.setUser(currentUser);
            else if (controller instanceof CustomerController c) c.setUser(currentUser);
            else if (controller instanceof CreateOrderController c) c.setUser(currentUser);

            Stage stage = (Stage) greeting.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Phone Store - " + title);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }
}