package com.phonestore.controller;

import com.phonestore.AppContext;
import com.phonestore.MainApp;
import entity.Brand;
import entity.Phone;
import entity.User;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PhoneController {
    @FXML private Label greeting;
    @FXML private TableView<Phone> phoneTable;
    @FXML private TableColumn<Phone, Number> idColumn;
    @FXML private TableColumn<Phone, String> nameColumn;
    @FXML private TableColumn<Phone, String> brandColumn;
    @FXML private TableColumn<Phone, String> specsColumn;
    @FXML private TableColumn<Phone, Number> priceColumn;
    @FXML private TableColumn<Phone, Number> stockColumn;

    @FXML private TextField nameField;
    @FXML private ComboBox<Brand> brandComboBox;
    @FXML private TextField specsField;
    @FXML private TextField priceField;

    private User currentUser;

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        nameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getName()));
        brandColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getBrand() == null ? "" : c.getValue().getBrand().getName()));
        specsColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getSpecs() == null ? "" : c.getValue().getSpecs()));
        priceColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPrice()));
        stockColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStockQuantity()));

        phoneTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getName());
                brandComboBox.setValue(selected.getBrand());
                specsField.setText(selected.getSpecs());
                priceField.setText(String.valueOf(selected.getPrice()));
            }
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
            AppContext.reloadBrands();
            AppContext.reloadPhones();
        }
        brandComboBox.setItems(FXCollections.observableArrayList(AppContext.brands().getAllBrands()));
        phoneTable.setItems(FXCollections.observableArrayList(AppContext.phones().getAllPhones()));
        clearForm();
    }

    @FXML
    private void addPhone() {
        try {
            String name = nameField.getText().trim();
            Brand brand = brandComboBox.getValue();
            String specs = specsField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());

            if (name.isEmpty() || brand == null || price < 0) {
                new Alert(Alert.AlertType.WARNING, "Vui lòng nhập đầy đủ tên máy, chọn hãng và giá hợp lệ.").showAndWait();
                return;
            }
            AppContext.phones().create(name, brand, specs, price);
            refresh();
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.WARNING, "Giá bán phải là số hợp lệ.").showAndWait();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void updatePhone() {
        Phone selected = phoneTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Vui lòng chọn điện thoại cần sửa.").showAndWait();
            return;
        }
        try {
            String name = nameField.getText().trim();
            Brand brand = brandComboBox.getValue();
            String specs = specsField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());

            if (name.isEmpty() || brand == null || price < 0) {
                new Alert(Alert.AlertType.WARNING, "Thông tin không hợp lệ.").showAndWait();
                return;
            }
            selected.setName(name);
            selected.setBrand(brand);
            selected.setSpecs(specs);
            selected.setPrice(price);
            AppContext.phones().update(selected);
            refresh();
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.WARNING, "Giá bán phải là số hợp lệ.").showAndWait();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void deletePhone() {
        Phone selected = phoneTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Vui lòng chọn điện thoại cần xóa.").showAndWait();
            return;
        }
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION,
                "Xóa điện thoại " + selected.getName() + "?", ButtonType.YES, ButtonType.NO);
        if (dialog.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

        try {
            AppContext.phones().delete(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    private void clearForm() {
        nameField.clear();
        brandComboBox.setValue(null);
        specsField.clear();
        priceField.clear();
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
            stage.setTitle("Phone Store - " + currentUser.getRole());
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }
}