package sn.mouhammad.isi.minisystemebancaire.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import sn.mouhammad.isi.minisystemebancaire.entity.Compte;
import sn.mouhammad.isi.minisystemebancaire.entity.FraisBancaire;
import sn.mouhammad.isi.minisystemebancaire.entity.Transaction;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutTransaction;
import sn.mouhammad.isi.minisystemebancaire.enumeration.TypeFrais;
import sn.mouhammad.isi.minisystemebancaire.enumeration.TypeTransaction;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.CompteRepository;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.FraisBancaireRepository;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.TransactionRepository;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.ICompte;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.IFraisBancaire;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.ITransaction;
import sn.mouhammad.isi.minisystemebancaire.utils.BankingUtils;
import sn.mouhammad.isi.minisystemebancaire.utils.NotificationUtils;
import javafx.scene.control.Alert.AlertType;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class TransactionController implements Initializable {

    @FXML
    private ComboBox<TypeTransaction> comboTypeTransaction;
    @FXML
    private ComboBox<Compte> comboCompteSource;
    @FXML
    private ComboBox<Compte> comboCompteDest;
    @FXML
    private VBox vboxCompteDest;
    @FXML
    private TextField txtMontant;
    @FXML
    private ComboBox<TypeTransaction> comboFiltreType;
    @FXML
    private TextField txtFiltreCompte;
    @FXML
    private TableView<Transaction> tableTransactions;
    @FXML
    private TableColumn<Transaction, Integer> colId;
    @FXML
    private TableColumn<Transaction, String> colDate;
    @FXML
    private TableColumn<Transaction, TypeTransaction> colType;
    @FXML
    private TableColumn<Transaction, Integer> colMontant;
    @FXML
    private TableColumn<Transaction, String> colSource;
    @FXML
    private TableColumn<Transaction, String> colDest;
    @FXML
    private TableColumn<Transaction, StatutTransaction> colStatut;

    private ITransaction transactionRepository = new TransactionRepository();
    private ICompte compteRepository = new CompteRepository();
    private IFraisBancaire fraisRepository = new FraisBancaireRepository();
    private ObservableList<Transaction> transactionList = FXCollections.observableArrayList();
    private ObservableList<Compte> compteList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        comboTypeTransaction.setItems(FXCollections.observableArrayList(TypeTransaction.values()));
        comboFiltreType.setItems(FXCollections.observableArrayList(TypeTransaction.values()));
        
        loadComptes();
        setupTable();
        loadTransactions();

        vboxCompteDest.setVisible(false);
        vboxCompteDest.setManaged(false);

        comboTypeTransaction.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == TypeTransaction.VIREMENT) {
                vboxCompteDest.setVisible(true);
                vboxCompteDest.setManaged(true);
            } else {
                vboxCompteDest.setVisible(false);
                vboxCompteDest.setManaged(false);
            }
        });

        // Custom cell factory for account combo boxes to show account number
        ListCell<Compte> cellFactory = new ListCell<>() {
            @Override
            protected void updateItem(Compte item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNumero() + " (" + item.getSolde() + " FCFA)");
                }
            }
        };
        comboCompteSource.setCellFactory(lv -> new ListCell<Compte>() {
            @Override
            protected void updateItem(Compte item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNumero() + " (" + item.getSolde() + " FCFA)");
            }
        });
        comboCompteSource.setButtonCell(new ListCell<Compte>() {
            @Override
            protected void updateItem(Compte item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNumero());
            }
        });
        
        comboCompteDest.setCellFactory(lv -> new ListCell<Compte>() {
            @Override
            protected void updateItem(Compte item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNumero() + " (" + item.getSolde() + " FCFA)");
            }
        });
        comboCompteDest.setButtonCell(new ListCell<Compte>() {
            @Override
            protected void updateItem(Compte item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNumero());
            }
        });
    }

    private void loadComptes() {
        compteList.setAll(compteRepository.getAll());
        comboCompteSource.setItems(compteList);
        comboCompteDest.setItems(compteList);
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(cellData -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            return new SimpleStringProperty(cellData.getValue().getDate().format(formatter));
        });
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colSource.setCellValueFactory(cellData -> {
            Compte source = cellData.getValue().getCompteSource();
            return new SimpleStringProperty(source != null ? source.getNumero() : "-");
        });
        colDest.setCellValueFactory(cellData -> {
            Compte dest = cellData.getValue().getCompteDestination();
            return new SimpleStringProperty(dest != null ? dest.getNumero() : "-");
        });
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    private void loadTransactions() {
        transactionList.setAll(transactionRepository.getAll());
        tableTransactions.setItems(transactionList);
    }

    @FXML
    void handleEffectuerTransaction(ActionEvent event) {
        TypeTransaction type = comboTypeTransaction.getValue();
        Compte source = comboCompteSource.getValue();
        String montantStr = txtMontant.getText();

        if (type == null || source == null || montantStr.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs obligatoires.", Alert.AlertType.ERROR);
            return;
        }

        int montant;
        try {
            montant = Integer.parseInt(montantStr);
            if (montant <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Montant invalide.", Alert.AlertType.ERROR);
            return;
        }

        Transaction transaction = new Transaction();
        transaction.setType(type);
        transaction.setMontant(montant);
        transaction.setCompteSource(source);
        transaction.setStatut(StatutTransaction.VALIDE);

        try {
            switch (type) {
                case DEPOT:
                    source.setSolde(source.getSolde() + montant);
                    break;
                case RETRAIT:
                    int fraisRetrait = BankingUtils.calculerFrais(montant, TypeFrais.RETRAIT_GAB);
                    if (source.getSolde() < (montant + fraisRetrait)) {
                        showAlert("Erreur", "Solde insuffisant pour le retrait et les frais (" + fraisRetrait + " FCFA).", Alert.AlertType.ERROR);
                        return;
                    }
                    source.setSolde(source.getSolde() - (montant + fraisRetrait));
                    
                    if (fraisRetrait > 0) {
                        FraisBancaire fb = new FraisBancaire(source, TypeFrais.RETRAIT_GAB, fraisRetrait);
                        fraisRepository.insert(fb);
                    }
                    break;
                case VIREMENT:
                    Compte dest = comboCompteDest.getValue();
                    if (dest == null) {
                        showAlert("Erreur", "Veuillez sélectionner un compte de destination.", Alert.AlertType.ERROR);
                        return;
                    }
                    if (source.getId() == dest.getId()) {
                        showAlert("Erreur", "Les comptes source et destination doivent être différents.", Alert.AlertType.ERROR);
                        return;
                    }
                    
                    int frais = BankingUtils.calculerFrais(montant, TypeFrais.VIREMENT);
                    if (source.getSolde() < (montant + frais)) {
                        showAlert("Erreur", "Solde insuffisant pour le virement et les frais (" + frais + " FCFA).", Alert.AlertType.ERROR);
                        return;
                    }
                    
                    transaction.setCompteDestination(dest);
                    source.setSolde(source.getSolde() - (montant + frais));
                    dest.setSolde(dest.getSolde() + montant);
                    
                    if (frais > 0) {
                        FraisBancaire fb = new FraisBancaire(source, TypeFrais.VIREMENT, frais);
                        fraisRepository.insert(fb);
                    }
                    
                    compteRepository.update(dest);
                    break;
            }

            compteRepository.update(source);
            transactionRepository.insert(transaction);
            
            String message = String.format("Transaction de %d FCFA (%s) effectuée sur le compte %s.", 
                    montant, type, source.getNumero());
            NotificationUtils.showPopup("Succès", message, AlertType.INFORMATION);
            
            // Simulation email au client
            if (source.getClient() != null) {
                NotificationUtils.sendEmailSimulation(
                    source.getClient().getEmail(),
                    "Avis de transaction - My Bank",
                    "Bonjour " + source.getClient().getPrenom() + ",\n\n" + message + "\n\nMerci de votre confiance."
                );
            }

            handleClear(null);
            loadTransactions();
            loadComptes(); // Refresh balances in combos
        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue lors de la transaction: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void handleClear(ActionEvent event) {
        comboTypeTransaction.getSelectionModel().clearSelection();
        comboCompteSource.getSelectionModel().clearSelection();
        comboCompteDest.getSelectionModel().clearSelection();
        txtMontant.clear();
    }

    @FXML
    void handleFiltrer(ActionEvent event) {
        TypeTransaction typeFiltre = comboFiltreType.getValue();
        String compteFiltre = txtFiltreCompte.getText();

        List<Transaction> filtered = transactionRepository.getAll().stream()
                .filter(t -> typeFiltre == null || t.getType() == typeFiltre)
                .filter(t -> compteFiltre.isEmpty() || 
                        (t.getCompteSource() != null && t.getCompteSource().getNumero().contains(compteFiltre)) ||
                        (t.getCompteDestination() != null && t.getCompteDestination().getNumero().contains(compteFiltre)))
                .collect(Collectors.toList());
        
        transactionList.setAll(filtered);
    }

    @FXML
    void handleRefresh(ActionEvent event) {
        comboFiltreType.getSelectionModel().clearSelection();
        txtFiltreCompte.clear();
        loadTransactions();
        loadComptes();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
