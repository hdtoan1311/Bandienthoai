package com.phonestore.controller;

import com.phonestore.AppContext;
import com.phonestore.MainApp;
import com.phonestore.OrderWorkflow;
import entity.Customer;
import entity.Order;
import entity.OrderItem;
import entity.Phone;
import entity.PhoneImei;
import entity.User;
import enums.Role;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class CreateOrderController {
    @FXML private Label greeting;
    @FXML private Label totalLabel;

    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private ComboBox<Phone> phoneComboBox;
    @FXML private ComboBox<PhoneImei> imeiComboBox;

    // Bảng giỏ hàng tạm trước khi thanh toán
    @FXML private TableView<OrderItem> cartTable;
    @FXML private TableColumn<OrderItem, String> phoneColumn;
    @FXML private TableColumn<OrderItem, String> imeiColumn;
    @FXML private TableColumn<OrderItem, Number> quantityColumn;
    @FXML private TableColumn<OrderItem, Number> priceColumn;

    private final ObservableList<OrderItem> cartItems = FXCollections.observableArrayList();
    private User currentUser;

    @FXML
    private void initialize() {
        phoneColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getPhone() == null ? "" : c.getValue().getPhone().getName()));
        imeiColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getImei() == null ? "" : c.getValue().getImei()));
        quantityColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getQuantity()));
        priceColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getUnitPrice()));

        cartTable.setItems(cartItems);

        // Khi chọn dòng điện thoại -> chỉ load các IMEI đang AVAILABLE của máy đó
        phoneComboBox.valueProperty().addListener((obs, old, selectedPhone) -> {
            if (selectedPhone == null) {
                imeiComboBox.setItems(FXCollections.observableArrayList());
            } else {
                List<PhoneImei> available = AppContext.imeis().findAvailableByPhone(selectedPhone.getId());
                imeiComboBox.setItems(FXCollections.observableArrayList(available));
            }
            imeiComboBox.setValue(null);
        });
    }

    public void setUser(User user) {
        currentUser = user;
        greeting.setText("Xin chào, " + user.getUsername());
        refresh();
    }

    @FXML
    private void refresh() {
        if (repository.StorageIO.mysqlEnabled()) {
            AppContext.reloadCustomers();
            AppContext.reloadPhones();
            AppContext.reloadImeis();
        }

        if (currentUser.getRole() == Role.ADMIN) {
            customerComboBox.setItems(FXCollections.observableArrayList(AppContext.customers().getAllCustomers()));
            customerComboBox.setDisable(false);
        } else {
            Customer self = currentUser.getCustomer();
            customerComboBox.setItems(FXCollections.observableArrayList(self == null ? List.of() : List.of(self)));
            customerComboBox.setValue(self);
            customerComboBox.setDisable(true);
        }

        phoneComboBox.setItems(FXCollections.observableArrayList(AppContext.phones().getAllPhones()));
        imeiComboBox.getItems().clear();
        cartItems.clear();
        updateTotal();
    }

    @FXML
    private void addToCart() {
        Phone phone = phoneComboBox.getValue();
        PhoneImei imei = imeiComboBox.getValue();

        if (phone == null || imei == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn điện thoại và mã IMEI còn hàng.").showAndWait();
            return;
        }

        boolean exists = cartItems.stream().anyMatch(item -> imei.getImeiCode().equals(item.getImei()));
        if (exists) {
            new Alert(Alert.AlertType.WARNING, "Mã IMEI này đã có trong giỏ hàng.").showAndWait();
            return;
        }

        OrderItem item = new OrderItem();
        item.setPhone(phone);
        item.setImei(imei.getImeiCode());
        item.setQuantity(1);
        item.setUnitPrice(phone.getPrice());

        cartItems.add(item);
        updateTotal();
    }

    @FXML
    private void removeFromCart() {
        OrderItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Vui lòng chọn sản phẩm trong giỏ để xóa.").showAndWait();
            return;
        }
        cartItems.remove(selected);
        updateTotal();
    }

    @FXML
    private void checkout() {
        Customer customer = customerComboBox.getValue();
        if (customer == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn khách hàng.").showAndWait();
            return;
        }
        if (cartItems.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Giỏ hàng đang trống.").showAndWait();
            return;
        }

        try {
            Order created = OrderWorkflow.createOrder(customer, new ArrayList<>(cartItems), currentUser);
            new Alert(Alert.AlertType.INFORMATION,
                    "Tạo đơn hàng #" + created.getId() + " thành công!").showAndWait();
            refresh();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    private void updateTotal() {
        double total = cartItems.stream()
                .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
                .sum();
        totalLabel.setText(String.format("Tổng tiền: %,.0f VNĐ", total));
    }

    @FXML
    private void backToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/phonestore/view/dashboard.fxml"));
            Scene scene = new Scene(loader.load(), 1100, 700);
            scene.getStylesheets().add(MainApp.class.getResource("/com/phonestore/css/style.css").toExternalForm());
            ((DashboardController) loader.getController()).setUser(currentUser);
            Stage stage = (Stage) greeting.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Phone Store - " + currentUser