package sn.mouhammad.isi.minisystemebancaire.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import sn.mouhammad.isi.minisystemebancaire.entity.Client;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutClient;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.ClientRepositoy;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

public class ClientController implements Initializable {

    // --- ÉLÉMENTS DU FXML ---
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTel;

    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colNom;
    @FXML private TableColumn<Client, String> colPrenom;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colTel;
    @FXML private TableColumn<Client, StatutClient> colStatut;

    // --- LOGIQUE MÉTIER ---
    private ClientRepositoy clientRepository;
    private ObservableList<Client> clientListObservable;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.clientRepository = new ClientRepositoy();
        this.clientListObservable = FXCollections.observableArrayList();

        // 1. Configuration des colonnes (Liaison avec les attributs de l'entité Client)
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        // 2. Charger les données
        loadClients();
    }

    // --- MÉTHODE: Charger les clients depuis la BD ---
    @FXML
    private void handleRefresh() {
        loadClients();
    }

    private void loadClients() {
        tableClients.getItems().clear();
        List<Client> clientsDb = clientRepository.getAll();
        clientListObservable.addAll(clientsDb);
        tableClients.setItems(clientListObservable);
    }

    // --- MÉTHODE: Ajouter un client ---
    @FXML
    private void handleAjouterClient() {
        // Validation simple
        if (txtNom.getText().isEmpty() || txtEmail.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Erreur", "Veuillez remplir les champs obligatoires.");
            return;
        }

        try {
            Client nouveauClient = new Client();
            nouveauClient.setNom(txtNom.getText());
            nouveauClient.setPrenom(txtPrenom.getText());
            nouveauClient.setEmail(txtEmail.getText());
            nouveauClient.setTelephone(txtTel.getText());
            nouveauClient.setDate_inscription(LocalDateTime.now());
            nouveauClient.setStatut(StatutClient.ACTIF); // Statut par défaut [cite: 9]

            // Insertion en base via le Repository
            clientRepository.insert(nouveauClient);

            // Mise à jour de l'affichage
            loadClients();
            handleClear();
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Client ajouté avec succès !");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur BDD", "Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    // --- MÉTHODE: Suspendre / Activer (Changement de statut) ---
    @FXML
    private void handleChangerStatut() {
        Client selectedClient = tableClients.getSelectionModel().getSelectedItem();

        if (selectedClient == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un client.");
            return;
        }

        // Bascule du statut (Logique Toggle)
        if (selectedClient.getStatut() == StatutClient.ACTIF) {
            selectedClient.setStatut(StatutClient.SUSPENDU); // [cite: 9]
        } else {
            selectedClient.setStatut(StatutClient.ACTIF); // [cite: 9]
        }

        // Mise à jour en base
        clientRepository.update(selectedClient);

        // Rafraîchir la table pour voir le changement
        tableClients.refresh();
    }

    // --- UTILS ---
    @FXML
    private void handleClear() {
        txtNom.clear();
        txtPrenom.clear();
        txtEmail.clear();
        txtTel.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}