package sn.mouhammad.isi.minisystemebancaire.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import sn.mouhammad.isi.minisystemebancaire.entity.Credit;
import sn.mouhammad.isi.minisystemebancaire.entity.Remboursement;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutCredit;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.CreditRepsoitroy;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.RemboursementRepository;

import java.io.IOException;
import java.time.LocalDateTime;

public class RemboursementController {

    @FXML private Label creditInfoLabel;
    @FXML private Label montantRestantLabel;
    @FXML private TextField montantPayerField;

    @FXML private TableView<Remboursement> remboursementTable;
    @FXML private TableColumn<Remboursement, Integer> idCol;
    @FXML private TableColumn<Remboursement, Integer> montantCol;
    @FXML private TableColumn<Remboursement, LocalDateTime> dateCol;

    private Credit currentCredit;
    private RemboursementRepository remboursementRepository = new RemboursementRepository();
    private CreditRepsoitroy creditRepository = new CreditRepsoitroy();
    private ObservableList<Remboursement> remboursementList = FXCollections.observableArrayList();

    @FXML private Button btnPayer;

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        montantCol.setCellValueFactory(new PropertyValueFactory<>("montant"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        
        remboursementTable.setItems(remboursementList);
    }

    public void setCredit(Credit credit) {
        this.currentCredit = credit;
        creditInfoLabel.setText("Crédit ID: " + credit.getId() + " - Client: " + credit.getClient().getNom() + " " + credit.getClient().getPrenom());
        loadRemboursements();
        updateMontantRestant();
    }

    private void loadRemboursements() {
        if (currentCredit != null) {
            remboursementList.setAll(remboursementRepository.getRemboursementsByCreditId(currentCredit.getId()));
        }
    }

    private void updateMontantRestant() {
        if (currentCredit != null) {
            int totalPaye = remboursementList.stream().mapToInt(Remboursement::getMontant).sum();
            int totalDu = currentCredit.getMontant() + (int)(currentCredit.getMontant() * (currentCredit.getTauxInteret() / 100));
            int restant = totalDu - totalPaye;
            montantRestantLabel.setText("Montant restant à rembourser : " + restant + " FCFA (Total dû : " + totalDu + ")");
            montantPayerField.setText(String.valueOf(currentCredit.getMensualite()));

            // Désactiver le bouton si déjà remboursé ou non accepté
            if (restant <= 0) {
                btnPayer.setDisable(true);
                if (currentCredit.getStatut() != StatutCredit.TERMINE) {
                    currentCredit.setStatut(StatutCredit.TERMINE);
                    creditRepository.update(currentCredit);
                }
            } else {
                btnPayer.setDisable(currentCredit.getStatut() != StatutCredit.ACCEPTE && currentCredit.getStatut() != StatutCredit.EN_COURS);
            }
        }
    }

    @FXML
    private void handlePayer() {
        if (currentCredit == null) return;

        try {
            int montant = Integer.parseInt(montantPayerField.getText());
            if (montant <= 0) {
                showError("Erreur", "Le montant doit être supérieur à zéro.");
                return;
            }

            Remboursement remboursement = new Remboursement(montant, currentCredit);
            remboursementRepository.insert(remboursement);
            
            loadRemboursements();
            updateMontantRestant();
            showInfo("Succès", "Paiement effectué avec succès.");
        } catch (NumberFormatException e) {
            showError("Erreur de saisie", "Veuillez saisir un montant valide.");
        }
    }

    @FXML
    private void handleRetour() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sn/mouhammad/isi/minisystemebancaire/Credits.fxml"));
            Parent view = loader.load();
            BorderPane mainPane = (BorderPane) remboursementTable.getScene().getRoot();
            mainPane.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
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
