package sn.mouhammad.isi.minisystemebancaire;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // 1. On charge le nouveau fichier FXML
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Dashboard.fxml"));

        // 2. On charge la scène (taille adaptée au Dashboard)
        Scene scene = new Scene(fxmlLoader.load(), 1000, 600);
        
        // 3. Chargement du fichier CSS
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        // 4. Titre de la fenêtre
        stage.setTitle("My Bank - Gestion Bancaire");
        
        // 5. Empêcher le redimensionnement en dessous d'une taille minimale
        stage.setMinWidth(900.0);
        stage.setMinHeight(600.0);

        stage.setScene(scene);
        stage.show();
    }
}
