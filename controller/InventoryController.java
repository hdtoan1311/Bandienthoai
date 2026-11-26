package com.phonestore.controller;

import com.phonestore.AppContext;
import com.phonestore.MainApp;
import entity.Phone;
import entity.StockImport;
import entity.User;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class InventoryController {
    @FXML private Label greeting;
    @FXML private TableView<StockImport> importTable;
    @FXML private TableColumn<StockImport, Number> idColumn;
    @FXML private TableColumn<StockImport, String> dateColumn;
    @FXML private TableColumn<StockImport, String> phoneColumn;
    @FXML private TableColumn<StockImport, Number> quantityColumn;
    @FXML private TableColumn<StockImport, Number> importPriceColumn;
    @FXML private TableColumn<StockImport, String> supplierColumn;

    @FXML private ComboBox<Phone> phoneComboBox;
    @FXML private TextField quantityField;
    @FXML private TextField importPriceField;
    @FXML private TextField supplierField;

    private User currentUser;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        dateColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getImportDate() == null ? "" : c.getValue().getImportDate().format(TIME)));
        phoneColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getPhone() == null ? "" : c.getValue().getPhone().getName()));
        quantityColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getQuantity()));
        importPriceColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getImportPrice()));
        supplierColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getSupplier() == null ? "" : c.getValue().getSupplier()));
    }

    public void setUser(User user) {
        currentUser = user;
        greeting.setText("Xin chào, " + user.getUsername());
        refresh();
    }

    @FXML
    private void refresh() {
        if (repository.StorageIO.mysqlEnabled()) {
            AppContext.reloadPhones();
            AppContext.reloadInventory();
        }
        phoneComboBox.setItems(FXCollections.observableArrayList(AppContext.phones().getAllPhones()));
        importTable.setItems(FXCollections.observableArrayList(AppContext.inventory().getAllImports()));
        clearForm();
    }

    @FXML
    private void importStock() {
        try {
            Phone phone = phoneComboBox.getValue();
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double importPrice = Double.parseDouble(importPriceField.getText().trim());
            String supplier = supplierField.getText().trim();

            if (phone == null || quantity <= 0 || importPrice < 0) {
                new Alert(Alert.AlertType.WARNING, "Vui lòng chọn điện thoại, số lượng > 0 và giá nhập hợp lệ.").showAndWait();
                return;
            }

            AppContext.inventory().importStock(phone, quantity, importPrice, supplier, currentUser);
            new Alert(Alert.AlertType.INFORMATION, "Đã nhập kho thành công " + quantity + " máy.").showAndWait();
            refresh();
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.WARNING, "Số lượng và giá nhập phải là số hợp lệ.").showAndWait();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    private void clearForm() {
        phoneComboBox.setValue(null);
        quantityField.clear();
        importPriceField.clear();
        supplierField.clear();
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