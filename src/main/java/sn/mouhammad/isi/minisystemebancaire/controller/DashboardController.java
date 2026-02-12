package sn.mouhammad.isi.minisystemebancaire.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import java.io.IOException;

public class DashboardController {

    @FXML
    private BorderPane mainBorderPane; // Lié au fx:id du FXML

    // Méthode générique pour changer de vue
    private void loadView(String fxmlFileName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sn/mouhammad/isi/minisystemebancaire/" + fxmlFileName));
            Parent view = loader.load();
            mainBorderPane.setCenter(view); // On remplace le centre !
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error", "Impossible de charger la vue : " + fxmlFileName);
        }
    }

    // Méthode pour afficher le dashboard initial
    private void showWelcomeScreen() {
        VBox welcomeBox = new VBox(20);
        welcomeBox.setAlignment(javafx.geometry.Pos.CENTER);
        
        Label titleLabel = new Label("Bienvenue dans My Bank");
        titleLabel.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold; -fx-font-size: 24px;");
        
        Label subtitleLabel = new Label("Sélectionnez une option dans le menu de gauche pour commencer");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
        
        welcomeBox.getChildren().addAll(titleLabel, subtitleLabel);
        mainBorderPane.setCenter(welcomeBox);
    }

    @FXML
    public void initialize() {
        afficherDashboard();
    }

    // --- ACTIONS DES BOUTONS DU MENU ---

    @FXML
    public void afficherDashboard() {
        loadView("AdminDashboard.fxml");
    }

    @FXML
    public void afficherClients() {
        loadView("Clients.fxml");
    }

    @FXML
    public void afficherComptes() {
        loadView("Comptes.fxml");
    }

    @FXML
    public void afficherCredits() {
        loadView("Credits.fxml");
    }

    @FXML
    public void afficherCartes() {
        loadView("Cartes.fxml");
    }

    @FXML
    public void afficherTransactions() {
        loadView("Transactions.fxml");
    }

    @FXML
    public void afficherTickets() {
        loadView("Tickets.fxml");
    }

    @FXML
    public void afficherRapports() {
        loadView("Rapports.fxml");
    }

    @FXML
    public void afficherAdmin() {
        // Rediriger vers les paramètres ou une autre vue admin si nécessaire
        // Pour l'instant on garde vide ou on affiche un message
        VBox messageBox = new VBox(20);
        messageBox.setAlignment(javafx.geometry.Pos.CENTER);
        Label messageLabel = new Label("Module Admin - Réservé pour une utilisation future");
        messageLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 16px;");
        messageBox.getChildren().add(messageLabel);
        mainBorderPane.setCenter(messageBox);
    }

    @FXML
    public void afficherParametres() {
        // Pour l'instant on affiche un message
        VBox messageBox = new VBox(20);
        messageBox.setAlignment(javafx.geometry.Pos.CENTER);
        
        Label messageLabel = new Label("Module Paramètres - En cours de développement");
        messageLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 16px;");
        
        messageBox.getChildren().add(messageLabel);
        mainBorderPane.setCenter(messageBox);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
