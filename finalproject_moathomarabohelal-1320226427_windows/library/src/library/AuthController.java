
package library;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.fxml.FXML;

public class AuthController {

    @FXML private TextField txtLoginUser;
    @FXML private PasswordField txtLoginPass;
    @FXML private TextField txtSignUpName;
    @FXML private TextField txtSignUpUser;
    @FXML private PasswordField txtSignUpPass;
    @FXML private Button btnSignIn;

    public static String currentLoggedInUser = "";

    @FXML
    void handleSignIn(ActionEvent event) {
        String user = txtLoginUser.getText().trim();
        String pass = txtLoginPass.getText().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            showAlert("Error", "Please fill all fields!");
            return;
        }

        if (user.equals("admin") && pass.equals("admin")) {
            currentLoggedInUser = "admin";
            navigateToDashboard();
            return;
        }

        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentLoggedInUser = user;
                    navigateToDashboard();
                } else {
                    showAlert("Failed", "Invalid Username or Password!");
                }
            }
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    void handleSignUp(ActionEvent event) {
        String fullName = txtSignUpName.getText().trim();
        String user = txtSignUpUser.getText().trim();
        String pass = txtSignUpPass.getText().trim();

        if (fullName.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            showAlert("Error", "Please complete all signup fields!");
            return;
        }

        String query = "INSERT INTO users (full_name, username, password) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, fullName);
            ps.setString(2, user);
            ps.setString(3, pass);
            ps.executeUpdate();
            showAlert("Success", "Account created successfully! Please login.");
        } catch (SQLException e) {
            showAlert("Error", "Username might be already taken.");
        }
    }

    private void navigateToDashboard() {
        try {
            Stage stage = (Stage) btnSignIn.getScene().getWindow();
            java.net.URL fxmlLocation = getClass().getResource("MainDashboard.fxml");
            
            if (fxmlLocation == null) {
                java.io.File file = new java.io.File("src/library/MainDashboard.fxml");
                if (file.exists()) {
                    fxmlLocation = file.toURI().toURL();
                }
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Dashboard - Islamic Library System");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}



