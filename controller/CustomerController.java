package com.phonestore.controller;

import com.phonestore.AppContext;
import com.phonestore.MainApp;
import entity.Customer;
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

public class CustomerController {
    @FXML private Label greeting;
    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, Number> idColumn;
    @FXML private TableColumn<Customer, String> nameColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;
    @FXML private TableColumn<Customer, String> emailColumn;
    @FXML private TableColumn<Customer, String> addressColumn;

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;

    private User currentUser;

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        nameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getName()));
        phoneColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getPhone() == null ? "" : c.getValue().getPhone()));
        emailColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getEmail() == null ? "" : c.getValue().getEmail()));
        addressColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getAddress() == null ? "" : c.getValue().getAddress()));

        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getName());
                phoneField.setText(selected.getPhone());
                emailField.setText(selected.getEmail());
                addressField.setText(selected.getAddress());
            }
        });
    }

    public void setUser(User user) {
        currentUser = user;
        greeting.setText("Xin chào, " + user.getUsername());
        refresh();
    }

    @FXML