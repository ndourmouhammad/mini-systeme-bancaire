package sn.mouhammad.isi.minisystemebancaire.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import sn.mouhammad.isi.minisystemebancaire.entity.Client;
import sn.mouhammad.isi.minisystemebancaire.entity.Credit;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutCredit;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.ClientRepositoy;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.CreditRepsoitroy;
import sn.mouhammad.isi.minisystemebancaire.utils.BankingUtils;

import java.io.IOException;
import java.util.List;

public class CreditController {

    @FXML private ComboBox<Client> clientComboBox;
    @FXML private TextField montantField;
    @FXML private TextField dureeField;
    @FXML private TextField tauxField;
    @FXML private Label mensualiteLabel;

    @FXML private TableView<Credit> creditTable;
    @FXML private TableColumn<Credit, Integer> idCol;
    @FXML private TableColumn<Credit, String> clientCol;
    @FXML private TableColumn<Credit, Integer> montantCol;
    @FXML private TableColumn<Credit, Integer> dureeCol;
    @FXML private TableColumn<Credit, Integer> mensualiteCol;
    @FXML private TableColumn<Credit, StatutCredit> statutCol;
    @FXML private Button btnApprouver;
    @FXML private Button btnRejeter;

    private CreditRepsoitroy creditRepository = new CreditRepsoitroy();
    private ClientRepositoy clientRepository = new ClientRepositoy();
    private ObservableList<Credit> creditList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        loadClients();
        loadCredits();
        
        // Gérer l'activation des boutons selon la sélection
        creditTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                boolean enAttente = newSelection.getStatut() == StatutCredit.EN_ATTENTE;
                btnApprouver.setDisable(!enAttente);
                btnRejeter.setDisable(!enAttente);
            } else {
                btnApprouver.setDisable(true);
                btnRejeter.setDisable(true);
            }
        });
    }

    private void setupTable() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        clientCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getClient().getNom() + " " + cellData.getValue().getClient().getPrenom()));
        montantCol.setCellValueFactory(new PropertyValueFactory<>("montant"));
        dureeCol.setCellValueFactory(new PropertyValueFactory<>("dureeMois"));
        mensualiteCol.setCellValueFactory(new PropertyValueFactory<>("mensualite"));
        statutCol.setCellValueFactory(new PropertyValueFactory<>("statut"));
        
        creditTable.setItems(creditList);
    }

    private void loadClients() {
        clientComboBox.setItems(FXCollections.observableArrayList(clientRepository.getAll()));
    }

    private void loadCredits() {
        creditList.setAll(creditRepository.getAll());
    }

    @FXML
    private void handleCalculer() {
        try {
            int montant = Integer.parseInt(montantField.getText());
            int duree = Integer.parseInt(dureeField.getText());
            double taux = Double.parseDouble(tauxField.getText());
            
            int mensualite = BankingUtils.calculerMensualite(montant, taux, duree);
            mensualiteLabel.setText("Mensualité : " + mensualite + " FCFA");
        } catch (NumberFormatException e) {
            showError("Erreur de saisie", "Veuillez saisir des valeurs numériques valides.");
        }
    }

    @FXML
    private void handleSoumettre() {
        Client client = clientComboBox.getValue();
        if (client == null) {
            showError("Erreur", "Veuillez sélectionner un client.");
            return;
        }

        try {
            int montant = Integer.parseInt(montantField.getText());
            int duree = Integer.parseInt(dureeField.getText());
            double taux = Double.parseDouble(tauxField.getText());
            int mensualite = BankingUtils.calculerMensualite(montant, taux, duree);

            Credit credit = new Credit(montant, taux, duree, mensualite, StatutCredit.EN_ATTENTE, client);
            creditRepository.insert(credit);
            
            loadCredits();
            clearFields();
            showInfo("Succès", "Demande de crédit soumise avec succès.");
        } catch (NumberFormatException e) {
            showError("Erreur de saisie", "Veuillez saisir des valeurs numériques valides.");
        }
    }

    @FXML
    private void handleVoirRemboursements() {
        Credit selectedCredit = creditTable.getSelectionModel().getSelectedItem();
        if (selectedCredit == null) {
            showError("Sélection", "Veuillez sélectionner un crédit dans la liste.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sn/mouhammad/isi/minisystemebancaire/Remboursements.fxml"));
            Parent view = loader.load();
            
            RemboursementController controller = loader.getController();
            controller.setCredit(selectedCredit);
            
            BorderPane mainPane = (BorderPane) creditTable.getScene().getRoot();
            mainPane.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger la vue des remboursements.");
        }
    }

    @FXML
    private void handleApprouver() {
        Credit selected = creditTable.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getStatut() == StatutCredit.EN_ATTENTE) {
            selected.setStatut(StatutCredit.ACCEPTE);
            creditRepository.update(selected);
            loadCredits();
            showInfo("Crédit Approuvé", "Le crédit a été accepté.");
        }
    }

    @FXML
    private void handleRejeter() {
        Credit selected = creditTable.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getStatut() == StatutCredit.EN_ATTENTE) {
            selected.setStatut(StatutCredit.REJETE);
            creditRepository.update(selected);
            loadCredits();
            showInfo("Crédit Rejeté", "Le crédit a été refusé.");
        }
    }

    private void clearFields() {
        montantField.clear();
        dureeField.clear();
        tauxField.clear();
        mensualiteLabel.setText("Mensualité : 0 FCFA");
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
