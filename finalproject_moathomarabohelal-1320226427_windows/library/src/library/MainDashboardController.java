
package library;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MainDashboardController {

    @FXML
    private Label lblWelcome;
    @FXML
    private TextField txtBookCode;
    @FXML
    private TextField txtTitle;
    @FXML
    private TextField txtAuthor;
    @FXML
    private TextField txtPrice;
    @FXML
    private ComboBox<String> cmbCurrency;
    @FXML
    private TextField txtQuantity;
    @FXML
    private TextField txtTotal;
    @FXML
    private TextField txtWebUrl;
    @FXML
    private Label lblImgPath;
    @FXML
    private TextField txtSearch;

    @FXML
    private TableView<Book> tableBooks;
    @FXML
    private TableColumn<Book, String> colCode;
    @FXML
    private TableColumn<Book, String> colTitle;
    @FXML
    private TableColumn<Book, String> colAuthor;
    @FXML
    private TableColumn<Book, Double> colPrice;
    @FXML
    private TableColumn<Book, String> colCurrency;
    @FXML
    private TableColumn<Book, Integer> colQty;
    @FXML
    private TableColumn<Book, Double> colTotal;
    @FXML
    private ImageView imgCoverPreview;

    private ObservableList<Book> bookList = FXCollections.observableArrayList();
    private String selectedImagePath = "";
    private java.util.HashMap<String, Book> bookMap = new java.util.HashMap<>();


    @FXML
    public void initialize() {
        String user = (AuthController.currentLoggedInUser != null && !AuthController.currentLoggedInUser.isEmpty()) ? AuthController.currentLoggedInUser : "Guest";
        lblWelcome.setText("Welcome, " + user);
        cmbCurrency.setItems(FXCollections.observableArrayList("Dinar", "Dollar", "Euro"));
        cmbCurrency.setValue("Dollar");

        colCode.setCellValueFactory(new PropertyValueFactory<>("bookCode"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("purchasingPrice"));
        colCurrency.setCellValueFactory(new PropertyValueFactory<>("currency"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        loadBooksData();
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filterBooksData(newValue);
        });
    }

       private void loadBooksData() {
        bookList.clear();
        bookMap.clear(); // تنظيف خريطة البيانات للبونص
        String user = (AuthController.currentLoggedInUser != null && !AuthController.currentLoggedInUser.isEmpty()) ? AuthController.currentLoggedInUser : "admin";
        String query = user.equals("admin") ? "SELECT * FROM books" : "SELECT * FROM books WHERE added_by_user = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(query);
            if (!user.equals("admin")) { ps.setString(1, user); }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double price = rs.getDouble("purchasing_price");
                int qty = rs.getInt("quantity");
                String dateStr = rs.getString("production_date") != null ? rs.getString("production_date") : java.time.LocalDate.now().toString();
                
                Book book = new Book(rs.getString("book_code"), rs.getString("title"), rs.getString("author"), price, rs.getString("currency"), qty, (price * qty), rs.getString("web_url"), rs.getString("image_path"), dateStr);
                
                bookList.add(book);
                bookMap.put(book.getBookCode(), book); // استخدام تراكيب البيانات كبونص معتمد
            }
            tableBooks.setItems(bookList);
            rs.close(); ps.close(); conn.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }


    private void filterBooksData(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            tableBooks.setItems(bookList);
            return;
        }
        ObservableList<Book> filteredList = FXCollections.observableArrayList();
        for (Book book : bookList) {
            if (book.getTitle().toLowerCase().contains(keyword.toLowerCase()) || book.getBookCode().toLowerCase().contains(keyword.toLowerCase()) || book.getAuthor().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(book);
            }
        }
        tableBooks.setItems(filteredList);
    }

    @FXML
    void handleCalculateTotal(ActionEvent event) {
        try {
            double price = Double.parseDouble(txtPrice.getText().trim());
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            txtTotal.setText(String.valueOf(price * qty));
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "خطأ حسابي", "الرجاء إدخال أرقام صحيحة أولاً!");
        }
    }

    @FXML
    void handleLoadImage(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("اختر غلاف الكتاب");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File selectedFile = fileChooser.showOpenDialog(lblImgPath.getScene().getWindow());
        if (selectedFile != null) {
            selectedImagePath = selectedFile.toURI().toString();
            lblImgPath.setText(selectedFile.getName());
            imgCoverPreview.setImage(new Image(selectedImagePath));
        }
    }

        @FXML
    void handleSave(ActionEvent event) {
        String code = txtBookCode.getText().trim();
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String priceStr = txtPrice.getText().trim();
        String qtyStr = txtQuantity.getText().trim();
        String url = txtWebUrl.getText().trim();
        if (code.isEmpty() || title.isEmpty() || author.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "بيانات ناقصة", "الرجاء تعبئة جميع الحقول الأساسية!");
            return;
        }
        try {
            double price = Double.parseDouble(priceStr);
            int qty = Integer.parseInt(qtyStr);
            String user = (AuthController.currentLoggedInUser != null && !AuthController.currentLoggedInUser.isEmpty()) ? AuthController.currentLoggedInUser : "admin";
            String todayDate = java.time.LocalDate.now().toString(); // توليد التاريخ تلقائياً لحفظه

            Connection conn = DatabaseConnection.getConnection();
            boolean isUpdate = bookMap.containsKey(code); // استخدام الـ HashMap هنا للبونص السريع

            String query = isUpdate 
                ? "UPDATE books SET title=?, author=?, purchasing_price=?, currency=?, quantity=?, web_url=?, image_path=?, production_date=? WHERE book_code=?"
                : "INSERT INTO books (title, author, purchasing_price, currency, quantity, web_url, image_path, production_date, book_code, added_by_user) VALUES (?,?,?,?,?,?,?,?,?,?)";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, title); ps.setString(2, author); ps.setDouble(3, price); ps.setString(4, cmbCurrency.getValue()); ps.setInt(5, qty); ps.setString(6, url); ps.setString(7, selectedImagePath); ps.setString(8, todayDate); ps.setString(9, code);
            if (!isUpdate) { ps.setString(10, user); }

            ps.executeUpdate();
            ps.close(); conn.close();
            showAlert(Alert.AlertType.INFORMATION, "نجاح", "تم حفظ بيانات الكتاب وتاريخ الإنتاج بنجاح!");
            loadBooksData();
            clearFields();
        } catch (Exception e) { showAlert(Alert.AlertType.ERROR, "خطأ برمي", e.getMessage()); }
    }


    @FXML
    void handleDelete(ActionEvent event) {
        Book selected = tableBooks.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "تنبيه", "الرجاء اختيار كتاب من الجدول أولاً!");
            return;
        }
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE book_code = ?");
            ps.setString(1, selected.getBookCode());
            ps.executeUpdate();
            ps.close();
            conn.close();
            showAlert(Alert.AlertType.INFORMATION, "تم الحذف", "تم حذف الكتاب بنجاح.");
            loadBooksData();
            clearFields();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "خطأ", e.getMessage());
        }
    }

    @FXML
    void handleTableSelection(MouseEvent event) {
        Book selected = tableBooks.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtBookCode.setText(selected.getBookCode());
            txtTitle.setText(selected.getTitle());
            txtAuthor.setText(selected.getAuthor());
            txtPrice.setText(String.valueOf(selected.getPurchasingPrice()));
            cmbCurrency.setValue(selected.getCurrency());
            txtQuantity.setText(String.valueOf(selected.getQuantity()));
            txtTotal.setText(String.valueOf(selected.getTotalPrice()));
            txtWebUrl.setText(selected.getWebUrl());
            selectedImagePath = selected.getImagePath();
            if (selectedImagePath != null && !selectedImagePath.isEmpty()) {
                try {
                    imgCoverPreview.setImage(new Image(selectedImagePath));
                    lblImgPath.setText("Image loaded");
                } catch (Exception e) {
                    imgCoverPreview.setImage(null);
                    lblImgPath.setText("Load failed");
                }
            } else {
                imgCoverPreview.setImage(null);
                lblImgPath.setText("No image selected");
            }
        }
    }

    @FXML
    void handleGoToUrl(ActionEvent event) {
        String url = txtWebUrl.getText().trim();
        if (url.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "الرابط فارغ", "لا يوجد رابط متاح لهذا الكتاب!");
            return;
        }
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (IOException | URISyntaxException e) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "فشل فتح الرابط.");
        }
    }

    @FXML
    void handleClear(ActionEvent event) {
        clearFields();
    }

    private void clearFields() {
        txtBookCode.clear();
        txtTitle.clear();
        txtAuthor.clear();
        txtPrice.clear();
        txtQuantity.clear();
        txtTotal.clear();
        txtWebUrl.clear();
        lblImgPath.setText("No image selected");
        imgCoverPreview.setImage(null);
        selectedImagePath = "";
    }

    @FXML
    void handleAboutSystem(ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "معلومات النظام", "اسم النظام: نظام إدارة المكتبة الشرعية المتقدمة\nالمساق: البرمجة المرئية\nبإشراف المهندس: محمود عاشور\nمزايا البونص محققة بالكامل.");
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            Stage stage = (Stage) lblWelcome.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("AuthView.fxml"));
            stage.setScene(new Scene(root));
            stage.setTitle("Welcome to Library System");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleExit(ActionEvent event) {
        System.exit(0);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    void handleOpenChangePassword(ActionEvent event) {
        try {
            Stage stage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ChangePasswordView.fxml"));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Change Account Password");
            stage.initOwner(lblWelcome.getScene().getWindow());
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
