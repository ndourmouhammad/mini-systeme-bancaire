package sn.mouhammad.isi.minisystemebancaire.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import sn.mouhammad.isi.minisystemebancaire.entity.Client;
import sn.mouhammad.isi.minisystemebancaire.entity.Compte;
import sn.mouhammad.isi.minisystemebancaire.enumeration.TypeCompte;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.ClientRepositoy;
import sn.mouhammad.isi.minisystemebancaire.repository.implement.CompteRepository;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

public class CompteController implements Initializable {

    // --- ÉLÉMENTS DU FXML ---
    @FXML private ComboBox<Client> comboClient;
    @FXML private ComboBox<TypeCompte> comboType;
    @FXML private TextField txtSoldeInitial;
    @FXML private TextField txtRechercheCompte;

    @FXML private TableView<Compte> tableComptes;
    @FXML private TableColumn<Compte, Integer> colId;
    @FXML private TableColumn<Compte, String> colNumero;
    @FXML private TableColumn<Compte, TypeCompte> colType;
    @FXML private TableColumn<Compte, Integer> colSolde;
    @FXML private TableColumn<Compte, String> colClient;
    @FXML private TableColumn<Compte, String> colDateCreation;

    @FXML private Label lblSoldeAffiche;

    // --- LOGIQUE MÉTIER ---
    private CompteRepository compteRepository;
    private ClientRepositoy clientRepository;
    private ObservableList<Compte> compteListObservable;
    private ObservableList<Client> clientListObservable;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.compteRepository = new CompteRepository();
        this.clientRepository = new ClientRepositoy();
        this.compteListObservable = FXCollections.observableArrayList();
        this.clientListObservable = FXCollections.observableArrayList();

        // Configuration des ComboBox
        setupComboBoxes();

        // Configuration des colonnes du tableau
        setupTableColumns();

        // Charger les données
        loadComptes();
    }

    private void setupComboBoxes() {
        // Charger les clients dans la ComboBox
        List<Client> clients = clientRepository.getAll();
        clientListObservable.addAll(clients);
        comboClient.setItems(clientListObservable);
        comboClient.setCellFactory(param -> new ListCell<Client>() {
            @Override
            protected void updateItem(Client client, boolean empty) {
                super.updateItem(client, empty);
                if (empty || client == null) {
                    setText(null);
                } else {
                    setText(client.getNom() + " " + client.getPrenom() + " (" + client.getEmail() + ")");
                }
            }
        });
        comboClient.setButtonCell(new ListCell<Client>() {
            @Override
            protected void updateItem(Client client, boolean empty) {
                super.updateItem(client, empty);
                if (empty || client == null) {
                    setText("Sélectionner un client");
                } else {
                    setText(client.getNom() + " " + client.getPrenom());
                }
            }
        });

        // Charger les types de compte
        comboType.setItems(FXCollections.observableArrayList(TypeCompte.values()));
        comboType.setButtonCell(new ListCell<TypeCompte>() {
            @Override
            protected void updateItem(TypeCompte type, boolean empty) {
                super.updateItem(type, empty);
                if (empty || type == null) {
                    setText("Sélectionner un type");
                } else {
                    setText(type.name());
                }
            }
        });
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colSolde.setCellValueFactory(new PropertyValueFactory<>("solde"));
        colClient.setCellValueFactory(cellData -> {
            Compte compte = cellData.getValue();
            if (compte.getClient() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                    compte.getClient().getNom() + " " + compte.getClient().getPrenom()
                );
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
        colDateCreation.setCellValueFactory(cellData -> {
            Compte compte = cellData.getValue();
            if (compte.getDate_creation() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                return new javafx.beans.property.SimpleStringProperty(
                    compte.getDate_creation().format(formatter)
                );
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        // Formater l'affichage du solde
        colSolde.setCellFactory(column -> new TableCell<Compte, Integer>() {
            @Override
            protected void updateItem(Integer solde, boolean empty) {
                super.updateItem(solde, empty);
                if (empty || solde == null) {
                    setText(null);
                } else {
                    setText(String.format("%,d FCFA", solde));
                }
            }
        });
    }

    // Charger les comptes depuis la BD ---
    @FXML
    private void handleRefresh() {
        loadComptes();
    }

    private void loadComptes() {
        tableComptes.getItems().clear();
        List<Compte> comptesDb = compteRepository.getAll();
        compteListObservable.clear();
        compteListObservable.addAll(comptesDb);
        tableComptes.setItems(compteListObservable);
    }

    // Ouvrir un nouveau compte ---
    @FXML
    private void handleOuvrirCompte() {
        // Validation
        if (comboClient.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Error", "Veuillez sélectionner un client.");
            return;
        }
        if (comboType.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Error", "Veuillez sélectionner un type de compte.");
            return;
        }

        try {
            // Générer un numéro de compte unique
            String numeroCompte = generateNumeroCompte();
            
            // Récupérer le solde initial (par défaut 0 si vide)
            int soldeInitial = 0;
            if (!txtSoldeInitial.getText().isEmpty()) {
                soldeInitial = Integer.parseInt(txtSoldeInitial.getText());
            }

            // Créer le nouveau compte
            Compte nouveauCompte = new Compte();
            nouveauCompte.setNumero(numeroCompte);
            nouveauCompte.setType(comboType.getValue());
            nouveauCompte.setSolde(soldeInitial);
            nouveauCompte.setClient(comboClient.getValue());
            nouveauCompte.setDate_creation(LocalDateTime.now());

            // Insertion en base via le Repository
            compteRepository.insert(nouveauCompte);

            // Mise à jour de l'affichage
            loadComptes();
            handleClear();
            showAlert(Alert.AlertType.INFORMATION, "Succès", 
                "Compte ouvert avec succès !\nNuméro de compte: " + numeroCompte);

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Le solde initial doit être un nombre valide.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur BDD", "Erreur lors de l'ouverture du compte : " + e.getMessage());
        }
    }

    // Fermer un compte ---
    @FXML
    private void handleFermerCompte() {
        Compte selectedCompte = tableComptes.getSelectionModel().getSelectedItem();

        if (selectedCompte == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un compte à fermer.");
            return;
        }

        // Vérifier si le compte a un solde
        if (selectedCompte.getSolde() != 0) {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirmation");
            confirmAlert.setHeaderText("Fermeture de compte");
            confirmAlert.setContentText("Le compte a un solde de " + selectedCompte.getSolde() + " FCFA.\n" +
                    "Voulez-vous vraiment fermer ce compte ?");
            
            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    fermerCompte(selectedCompte);
                }
            });
        } else {
            fermerCompte(selectedCompte);
        }
    }

    private void fermerCompte(Compte compte) {
        try {
            compteRepository.delete(compte);
            loadComptes();
            handleClear();
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Compte fermé avec succès !");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur BDD", "Erreur lors de la fermeture du compte : " + e.getMessage());
        }
    }

    // Afficher le solde d'un compte ---
    @FXML
    private void handleAfficherSolde() {
        Compte selectedCompte = tableComptes.getSelectionModel().getSelectedItem();

        if (selectedCompte == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un compte.");
            return;
        }

        // Afficher le solde dans le label
        lblSoldeAffiche.setText(String.format("%,d FCFA", selectedCompte.getSolde()));
        lblSoldeAffiche.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2980b9;");
        
        // Afficher aussi une alerte avec les détails
        String details = String.format(
            "Numéro de compte: %s\n" +
            "Type: %s\n" +
            "Client: %s %s\n" +
            "Solde actuel: %,d FCFA\n" +
            "Date de création: %s",
            selectedCompte.getNumero(),
            selectedCompte.getType(),
            selectedCompte.getClient().getNom(),
            selectedCompte.getClient().getPrenom(),
            selectedCompte.getSolde(),
            selectedCompte.getDate_creation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        );
        
        showAlert(Alert.AlertType.INFORMATION, "Solde du compte", details);
    }

    // --- MÉTHODE: Rechercher un compte par numéro ---
    @FXML
    private void handleRechercherCompte() {
        String numero = txtRechercheCompte.getText().trim();
        
        if (numero.isEmpty()) {
            loadComptes();
            return;
        }

        Compte compte = compteRepository.getCompteByNumero(numero);
        if (compte != null) {
            compteListObservable.clear();
            compteListObservable.add(compte);
            tableComptes.setItems(compteListObservable);
            tableComptes.getSelectionModel().select(compte);
        } else {
            showAlert(Alert.AlertType.WARNING, "Recherche", "Aucun compte trouvé avec le numéro : " + numero);
        }
    }

    // --- UTILS ---
    @FXML
    private void handleClear() {
        comboClient.setValue(null);
        comboType.setValue(null);
        txtSoldeInitial.clear();
        txtRechercheCompte.clear();
        lblSoldeAffiche.setText("---");
        lblSoldeAffiche.setStyle("");
    }

    private String generateNumeroCompte() {
        // Générer un numéro de compte unique (format: COMPTE-YYYYMMDD-XXXX)
        String prefix = "COMPTE-";
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return prefix + date + "-" + random;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
