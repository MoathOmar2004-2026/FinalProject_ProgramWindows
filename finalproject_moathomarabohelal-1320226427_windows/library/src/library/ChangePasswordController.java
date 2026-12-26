
package library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

public class ChangePasswordController {

    @FXML private PasswordField txtOldPass;
    @FXML private PasswordField txtNewPass;
    @FXML private PasswordField txtConfirmPass;

    @FXML
    void handleChange(ActionEvent event) {
        String oldPass = txtOldPass.getText().trim();
        String newPass = txtNewPass.getText().trim();
        String confirmPass = txtConfirmPass.getText().trim();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            showAlert("Error", "Please fill all fields!");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            showAlert("Error", "New password and confirmation do not match!");
            return;
        }

        String user = AuthController.currentLoggedInUser;

        // التحقق من صحة كلمة المرور القديمة أولاً من قاعدة البيانات
        String checkQuery = "SELECT * FROM users WHERE username = ? AND password = ?";
        String updateQuery = "UPDATE users SET password = ? WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkQuery)) {
            
            checkPs.setString(1, user);
            checkPs.setString(2, oldPass);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                // تحديث كلمة المرور الجديدة
                try (PreparedStatement updatePs = conn.prepareStatement(updateQuery)) {
                    updatePs.setString(1, newPass);
                    updatePs.setString(2, user);
                    updatePs.executeUpdate();
                    showAlert("Success", "Password updated successfully!");
                    handleClose(event);
                }
            } else {
                showAlert("Error", "Current password is incorrect!");
            }
            rs.close();
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    void handleClose(ActionEvent event) {
        Stage stage = (Stage) txtOldPass.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}


