package sn.mouhammad.isi.minisystemebancaire.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import sn.mouhammad.isi.minisystemebancaire.entity.CarteBancaire;
import sn.mouhammad.isi.minisystemebancaire.entity.Compte;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutCarte;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.CarteBancaireRepository;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.CompteRepository;
import sn.mouhammad.isi.minisystemebancaire.utils.BankingUtils;
import sn.mouhammad.isi.minisystemebancaire.utils.NotificationUtils;
import javafx.scene.control.Alert.AlertType;

import java.time.LocalDateTime;

public class CarteBancaireController {

    @FXML private ComboBox<Compte> compteComboBox;
    @FXML private PasswordField pinField;
    @FXML private TextField numeroField;
    @FXML private TextField cvvField;

    @FXML private TableView<CarteBancaire> carteTable;
    @FXML private TableColumn<CarteBancaire, String> numeroCol;
    @FXML private TableColumn<CarteBancaire, LocalDateTime> expCol;
    @FXML private TableColumn<CarteBancaire, StatutCarte> statutCol;
    @FXML private TableColumn<CarteBancaire, String> compteCol;
    @FXML private TableColumn<CarteBancaire, String> cvvCol;

    private CarteBancaireRepository carteRepository = new CarteBancaireRepository();
    private CompteRepository compteRepository = new CompteRepository();
    private ObservableList<CarteBancaire> carteList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        loadComptes();
        loadCartes();
    }

    private void setupTable() {
        numeroCol.setCellValueFactory(new PropertyValueFactory<>("numero"));
        expCol.setCellValueFactory(new PropertyValueFactory<>("dateExpiration"));
        statutCol.setCellValueFactory(new PropertyValueFactory<>("statut"));
        compteCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCompte().getNumero()));
        cvvCol.setCellValueFactory(new PropertyValueFactory<>("cvv"));
        
        carteTable.setItems(carteList);
    }

    private void loadComptes() {
        compteComboBox.setItems(FXCollections.observableArrayList(compteRepository.getAll()));
    }

    private void loadCartes() {
        carteList.setAll(carteRepository.getAll());
    }



    private void handleClear() {
        numeroField.clear();
        cvvField.clear();
        pinField.clear();
    }

    @FXML
    private void handleCreerCarte() {
        Compte compte = compteComboBox.getValue();
        String pin = pinField.getText();

        if (compte == null || pin.isEmpty()) {
            showError("Erreur", "Veuillez sélectionner un compte et saisir un code PIN.");
            return;
        }

        String numero = BankingUtils.generateCardNumber();
        String cvv = BankingUtils.generateCVV();
        LocalDateTime expiration = LocalDateTime.now().plusYears(4);

        CarteBancaire carte = new CarteBancaire(numero, cvv, expiration, 0, StatutCarte.ACTIVE, compte, pin);
        carteRepository.insert(carte);
        
        numeroField.setText(numero);
        cvvField.setText(cvv);
        
        NotificationUtils.showPopup("Succès", "Carte bancaire créée avec succès.", AlertType.INFORMATION);
        
        // Simulation email
        if (compte.getClient() != null) {
            NotificationUtils.sendEmailSimulation(
                compte.getClient().getEmail(),
                "Nouvelle carte bancaire - My Bank",
                "Bonjour " + compte.getClient().getPrenom() + ",\n\nVotre nouvelle carte bancaire portant le numéro " + numero + " a été créée avec succès.\nDate d'expiration : " + expiration + "\n\nMerci de votre confiance."
            );
        }

        loadCartes();
        handleClear();
    }

    @FXML
    private void handleToggleStatut() {
        CarteBancaire selected = carteTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Sélection", "Veuillez sélectionner une carte.");
            return;
        }

        if (selected.getStatut() == StatutCarte.ACTIVE) {
            selected.setStatut(StatutCarte.BLOQUEE);
        } else {
            selected.setStatut(StatutCarte.ACTIVE);
        }

        carteRepository.update(selected);
        loadCartes();
    }

    @FXML
    private void handleSupprimer() {
        CarteBancaire selected = carteTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Sélection", "Veuillez sélectionner une carte.");
            return;
        }

        carteRepository.delete(selected);
        loadCartes();
        showInfo("Succès", "Carte supprimée.");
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
