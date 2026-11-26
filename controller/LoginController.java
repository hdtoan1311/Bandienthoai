package com.phonestore.controller;

import com.phonestore.AppContext;
import com.phonestore.MainApp;
import entity.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng nhập đầy đủ tài khoản và mật khẩu.").showAndWait();
            return;
        }

        User user = AppContext.users().authenticate(username, password);
        if (user == null) {
            new Alert(Alert.AlertType.ERROR, "Sai tên đăng nhập hoặc mật khẩu.").showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/phonestore/view/dashboard.fxml"));
            Scene scene = new Scene(loader.load(), 1100, 700);
            scene.getStylesheets().add(MainApp.class.getResource("/com/phonestore/css/style.css").toExternalForm());
            ((DashboardController) loader.getController()).setUser(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Phone Store - " + user.getRole());
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }
}