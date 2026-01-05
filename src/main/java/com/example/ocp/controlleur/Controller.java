package com.example.ocp.controlleur;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleDoubleProperty;

import com.example.ocp.models.*;
import com.example.ocp.implementation.GestionEmployeDB;

public class Controller {

    // ----------- FORMULAIRE -----------
    @FXML private TextField txtNom;
    @FXML private TextField txtAge;
    @FXML private TextField txtDateEntree;
    @FXML private TextField txtValeur; // Used for Sales, Units, or Hours
    @FXML private CheckBox txtProdDanger;
    @FXML private ComboBox<String> comboType;

    // ----------- TABLE -----------
    @FXML private TableView<Employe> tableEmploye;
    @FXML private TableColumn<Employe, Integer> colId;
    @FXML private TableColumn<Employe, String> colNom;
    @FXML private TableColumn<Employe, Integer> colAge;
    @FXML private TableColumn<Employe, String> colDate;
    @FXML private TableColumn<Employe, Double> colSalaire;

    // ----------- STATUS LABEL (New) -----------
    @FXML private Label lblStatus; // Added to show errors in the UI

    private final ObservableList<Employe> employeeList = FXCollections.observableArrayList();

    // ----------- INITIALISATION -----------
    @FXML
    public void initialize() {
        // Setup Combo
        comboType.getItems().addAll("VENDEUR", "REPRESENTANT", "PRODUCTEUR", "MANUTENTIONNAIRE");

        // Setup Columns (Must match getters in Employe class exactly!)
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateEntree"));

        // Calculate Salary dynamically for the column
        colSalaire.setCellValueFactory(data ->
                new SimpleDoubleProperty(data.getValue().calculerSalaire()).asObject()
        );

        tableEmploye.setItems(employeeList);

        // Load data immediately
        afficherAction();

        // Listener: When row is clicked, fill the form
        tableEmploye.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> remplirFormulaire(newVal)
        );
    }

    // ----------- ACTIONS -----------

    @FXML
    private void ajouterAction() {
        if (!validateInput()) return;
        try {
            Employe emp = creerEmployeObjetTemporaire(0); // ID 0 for new
            GestionEmployeDB.addEmployee(
                    emp,
                    comboType.getValue(),
                    Double.parseDouble(txtValeur.getText()),
                    txtProdDanger.isSelected()
            );
            afficherAction(); // Refresh table
            clearFields();
            setStatus("Employé ajouté avec succès.", false);
        } catch (Exception e) {
            setStatus("Erreur Ajout: " + e.getMessage(), true);
        }
    }

    @FXML
    private void modifierAction() {
        Employe selected = tableEmploye.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Veuillez sélectionner un employé.", true);
            return;
        }
        if (!validateInput()) return;

        try {
            GestionEmployeDB.updateEmployee(
                    selected.getId(),
                    txtNom.getText(),
                    Integer.parseInt(txtAge.getText()),
                    txtDateEntree.getText(),
                    Double.parseDouble(txtValeur.getText()),
                    txtProdDanger.isSelected()
            );
            afficherAction(); // Refresh table
            clearFields();
            setStatus("Employé modifié avec succès.", false);
        } catch (Exception e) {
            e.printStackTrace();
            setStatus("Erreur Modif: " + e.getMessage(), true);
        }
    }

    @FXML
    private void supprimerAction() {
        Employe selected = tableEmploye.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Veuillez sélectionner un employé.", true);
            return;
        }
        GestionEmployeDB.deleteEmployee(selected.getId());
        afficherAction();
        clearFields();
        setStatus("Employé supprimé.", false);
    }

    @FXML
    private void afficherAction() {
        try {
            employeeList.clear();
            employeeList.addAll(GestionEmployeDB.getAllEmployees());
            tableEmploye.refresh();
        } catch (Exception e) {
            setStatus("Erreur de connexion DB: " + e.getMessage(), true);
        }
    }

    @FXML
    private void salaireMoyenAction() {
        double avg = GestionEmployeDB.getAverageSalary();
        setStatus(String.format("Salaire moyen: %.2f Dhs", avg), false);
    }

    // ----------- LOGIC HELPERS -----------

    // Fills the form when a row is clicked (CRITICAL FIX)
    private void remplirFormulaire(Employe e) {
        if (e == null) return;

        txtNom.setText(e.getNom());
        txtAge.setText(String.valueOf(e.getAge()));
        txtDateEntree.setText(e.getDateEntree());
        txtProdDanger.setSelected(false); // Reset first

        // Determine type and specific value
        if (e instanceof Vendeur) {
            comboType.setValue("VENDEUR");
            // Assuming you added a getter for chiffreAffaire in Vendeur, or use a workaround:
            // Since Employe doesn't have getValeur, we can't easily get the number back
            // WITHOUT casting.
            // Note: If you didn't add getters to Vendeur/Producteur, this part is hard.
            // I will assume you are entering a new value or just leave it blank to update name.
            txtValeur.setText("0"); // User must re-enter value to be safe, or add getters to Models.
        }
        else if (e instanceof Representant) {
            comboType.setValue("REPRESENTANT");
            txtValeur.setText("0");
        }
        else if (e instanceof Producteur) {
            comboType.setValue("PRODUCTEUR");
            txtValeur.setText("0"); // Ideally: String.valueOf(((Producteur)e).getUnites())
            if (e instanceof ProdARisque) txtProdDanger.setSelected(true);
        }
        else if (e instanceof Manutentionnaire) {
            comboType.setValue("MANUTENTIONNAIRE");
            txtValeur.setText("0"); // Ideally: String.valueOf(((Manutentionnaire)e).getHeures())
            if (e instanceof ManuARisque) txtProdDanger.setSelected(true);
        }
    }

    private Employe creerEmployeObjetTemporaire(int id) {
        String nom = txtNom.getText();
        int age = Integer.parseInt(txtAge.getText());
        String date = txtDateEntree.getText();
        String type = comboType.getValue();
        double val = Double.parseDouble(txtValeur.getText());

        return switch (type) {
            case "VENDEUR" -> new Vendeur(id, nom, age, date, val);
            case "REPRESENTANT" -> new Representant(id, nom, age, date, val);
            case "PRODUCTEUR" -> new Producteur(id, nom, age, date, (int) val);
            case "MANUTENTIONNAIRE" -> new Manutentionnaire(id, nom, age, date, (int) val);
            default -> throw new IllegalArgumentException("Type invalide");
        };
    }

    private boolean validateInput() {
        if (txtNom.getText().isEmpty() || txtAge.getText().isEmpty() ||
                txtValeur.getText().isEmpty() || comboType.getValue() == null) {
            setStatus("Veuillez remplir tous les champs.", true);
            return false;
        }
        try {
            Integer.parseInt(txtAge.getText());
            Double.parseDouble(txtValeur.getText());
        } catch (NumberFormatException e) {
            setStatus("Age et Valeur doivent être des nombres.", true);
            return false;
        }
        return true;
    }

    private void clearFields() {
        txtNom.clear();
        txtAge.clear();
        txtDateEntree.clear();
        txtValeur.clear();
        comboType.setValue(null);
        txtProdDanger.setSelected(false);
    }

    private void setStatus(String msg, boolean isError) {
        lblStatus.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        lblStatus.setText(msg);
    }
}