package com.phonestore.controller;

import com.phonestore.AppContext;
import com.phonestore.MainApp;
import entity.Brand;
import entity.User;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class BrandController {
    @FXML private Label greeting;
    @FXML private TableView<Brand> brandTable;
    @FXML private TableColumn<Brand, Number> idColumn;
    @FXML private TableColumn<Brand, String> nameColumn;
    @FXML private TableColumn<Brand, String> countryColumn;

    @FXML private TextField nameField;
    @FXML private TextField countryField;

    private User currentUser;

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        nameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getName()));
        countryColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getCountry() == null ? "" : c.getValue().getCountry()));

        brandTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getName());
                countryField.setText(selected.getCountry());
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
        if (repository.StorageIO.mysqlEnabled()) AppContext.reloadBrands();
        brandTable.setItems(FXCollections.observableArrayList(AppContext.brands().getAllBrands()));
        clearForm();
    }

    @FXML
    private void addBrand() {
        String name = nameField.getText().trim();
        String country = countryField.getText().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Tên hãng không được để trống.").showAndWait();
            return;
        }
        try {
            AppContext.brands().create(name, country);
            refresh();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void updateBrand() {
        Brand selected = brandTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Vui lòng chọn một hãng để sửa.").showAndWait();
            return;
        }
        String name = nameField.getText().trim();
        String country = countryField.getText().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Tên hãng không được để trống.").showAndWait();
            return;
        }
        try {
            selected.setName(name);
            selected.setCountry(country);
            AppContext.brands().update(selected);
            refresh();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void deleteBrand() {
        Brand selected = brandTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Vui lòng chọn một hãng để xóa.").showAndWait();
            return;
        }
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION,
                "Xóa hãng " + selected.getName() + "?", ButtonType.YES, ButtonType.NO);
        if (dialog.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

        try {
            AppContext.brands().delete(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    private void clearForm() {
        nameField.clear();
        countryField.clear();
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