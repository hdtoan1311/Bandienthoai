package com.phonestore.controller;

import com.phonestore.AppContext;
import com.phonestore.MainApp;
import entity.Phone;
import entity.PhoneImei;
import entity.User;
import enums.ImeiStatus;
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

public class ImeiController {
    @FXML private Label greeting;
    @FXML private TableView<PhoneImei> imeiTable;
    @FXML private TableColumn<PhoneImei, Number> idColumn;
    @FXML private TableColumn<PhoneImei, String> imeiColumn;
    @FXML private TableColumn<PhoneImei, String> phoneColumn;
    @FXML private TableColumn<PhoneImei, String> colorColumn;
    @FXML private TableColumn<PhoneImei, String> statusColumn;

    @FXML private ComboBox<Phone> phoneComboBox;
    @FXML private TextField imeiField;
    @FXML private TextField colorField;
    @FXML private ComboBox<ImeiStatus> statusComboBox;

    private User currentUser;

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        imeiColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getImeiCode()));
        phoneColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getPhone() == null ? "" : c.getValue().getPhone().getName()));
        colorColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getColor() == null ? "" : c.getValue().getColor()));
        statusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus().name()));

        statusComboBox.setItems(FXCollections.observableArrayList(ImeiStatus.values()));

        imeiTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                phoneComboBox.setValue(selected.getPhone());
                imeiField.setText(selected.getImeiCode());
                colorField.setText(selected.getColor());
                statusComboBox.setValue(selected.getStatus());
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
            AppContext.reloadPhones();
            AppContext.reloadImeis();
        }
        phoneComboBox.setItems(FXCollections.observableArrayList(AppContext.phones().getAllPhones()));
        imeiTable.setItems(FXCollections.observableArrayList(AppContext.imeis().getAllImeis()));
        clearForm();
    }

    @FXML
    private void addImei() {
        Phone phone = phoneComboBox.getValue();
        String imeiCode = imeiField.getText().trim();
        String color = colorField.getText().trim();
        if (phone == null || imeiCode.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn điện thoại và nhập mã IMEI.").showAndWait();
            return;
        }
        try {
            AppContext.imeis().create(phone, imeiCode, color, ImeiStatus.AVAILABLE);
            refresh();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void updateStatus() {
        PhoneImei selected = imeiTable.getSelectionModel().getSelectedItem();
        ImeiStatus newStatus = statusComboBox.getValue();
        if (selected == null || newStatus == null) {
            new Alert(Alert.AlertType.INFORMATION, "Vui lòng chọn IMEI và trạng thái mới.").showAndWait();
            return;
        }
        try {
            selected.setColor(colorField.getText().trim());
            selected.setStatus(newStatus);
            AppContext.imeis().update(selected);
            refresh();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void deleteImei() {
        PhoneImei selected = imeiTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Vui lòng chọn IMEI cần xóa.").showAndWait();
            return;
        }
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION,
                "Xóa mã IMEI " + selected.getImeiCode() + "?", ButtonType.YES, ButtonType.NO);
        if (dialog.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

        try {
            AppContext.imeis().delete(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    private void clearForm() {
        phoneComboBox.setValue(null);
        imeiField.clear();
        colorField.clear();
        statusComboBox.setValue(ImeiStatus.AVAILABLE);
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