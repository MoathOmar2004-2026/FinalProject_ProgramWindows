
package library;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.File;
import java.net.URL;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        URL fxmlLocation = MainApp.class.getResource("AuthView.fxml");
        
        // الحل السحري: إذا لم يجد الملف في البناء، سيقرأه مباشرة من مجلد المشروع الفعلي
        if (fxmlLocation == null) {
            File file = new File("src/library/AuthView.fxml");
            if (file.exists()) {
                fxmlLocation = file.toURI().toURL();
            }
        }
        
        if (fxmlLocation == null) {
            System.err.println("CRITICAL ERROR: AuthView.fxml cannot be found anywhere!");
            return;
        }
        
        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        Parent root = loader.load();
        
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Islamic Library Knowledge System");
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}







