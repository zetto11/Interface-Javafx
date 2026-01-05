package com.example.ocp.implementation;

import com.example.ocp.connection.DBConnection;
import com.example.ocp.models.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestionEmployeDB {

    // Added 'salaire' to the update statement so modifying value updates salary
    private static final String INSERT_SQL =
            "INSERT INTO Employe(nom, age, date_entree, type_employe, valeur, salaire, a_risque) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_SQL = "SELECT * FROM Employe";

    // We must select the type first to recalculate salary during update
    private static final String SELECT_TYPE_SQL = "SELECT type_employe FROM Employe WHERE id = ?";

    private static final String UPDATE_SQL =
            "UPDATE Employe SET nom=?, age=?, date_entree=?, valeur=?, a_risque=?, salaire=? WHERE id=?";

    private static final String DELETE_SQL = "DELETE FROM Employe WHERE id=?";

    private static final String AVG_SALARY_SQL = "SELECT AVG(salaire) AS moyenne FROM Employe";

    public static void addEmployee(Employe e, String type, double value, boolean risk) {

        // 1. Create the CORRECT object type locally to ensure salary is accurate.
        // (The Controller might pass a generic Producteur, but we need ProdARisque if risk is true)
        Employe tempForCalc = createEmployeFromType(0, e.getNom(), e.getAge(), e.getDateEntree(), type, value, risk);
        double realSalary = tempForCalc.calculerSalaire();

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(INSERT_SQL)) {

            stmt.setString(1, e.getNom());
            stmt.setInt(2, e.getAge());
            stmt.setString(3, e.getDateEntree());
            stmt.setString(4, type);
            stmt.setDouble(5, value);
            stmt.setDouble(6, realSalary); // Use the correctly calculated salary
            stmt.setBoolean(7, risk);

            stmt.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("Erreur lors de l'ajout de l'employé", ex);
        }
    }

    public static List<Employe> getAllEmployees() {
        List<Employe> employees = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL_SQL)) {

            while (rs.next()) {
                employees.add(
                        createEmployeFromType(
                                rs.getInt("id"),
                                rs.getString("nom"),
                                rs.getInt("age"),
                                rs.getString("date_entree"),
                                rs.getString("type_employe"),
                                rs.getDouble("valeur"),
                                rs.getBoolean("a_risque")
                        )
                );
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Erreur lors du chargement des employés", ex);
        }

        return employees;
    }

    public static void updateEmployee(int id, String name, int age, String date, double value, boolean risk) {

        // Step 1: We need to know the employee TYPE to recalculate the salary correctly.
        String type = "";
        try (PreparedStatement typeStmt = DBConnection.getConnection().prepareStatement(SELECT_TYPE_SQL)) {
            typeStmt.setInt(1, id);
            ResultSet rs = typeStmt.executeQuery();
            if (rs.next()) {
                type = rs.getString("type_employe");
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Erreur lors de la récupération du type pour update", ex);
        }

        // Step 2: Calculate new salary
        Employe temp = createEmployeFromType(id, name, age, date, type, value, risk);
        double newSalary = temp.calculerSalaire();

        // Step 3: Update Database
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, date);
            stmt.setDouble(4, value);
            stmt.setBoolean(5, risk);
            stmt.setDouble(6, newSalary); // Update the salary column!
            stmt.setInt(7, id);

            stmt.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("Erreur lors de la modification", ex);
        }
    }

    public static void deleteEmployee(int id) {
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(DELETE_SQL)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Erreur lors de la suppression", ex);
        }
    }

    public static double getAverageSalary() {
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(AVG_SALARY_SQL)) {

            if (rs.next()) {
                return rs.getDouble("moyenne");
            }
            return 0.0;

        } catch (SQLException ex) {
            throw new RuntimeException("Erreur calcul salaire moyen", ex);
        }
    }

    // Helper to generate specific subclasses based on DB data
    private static Employe createEmployeFromType(int id, String nom, int age, String dateEntree, String type, double value, boolean risk) {

        if (type == null) type = "";

        return switch (type.toUpperCase()) {
            case "VENDEUR" -> new Vendeur(id, nom, age, dateEntree, value);
            case "REPRESENTANT" -> new Representant(id, nom, age, dateEntree, value);
            case "PRODUCTEUR" -> risk
                    ? new ProdARisque(id, nom, age, dateEntree, (int) value)
                    : new Producteur(id, nom, age, dateEntree, (int) value);
            case "MANUTENTIONNAIRE" -> risk
                    ? new ManuARisque(id, nom, age, dateEntree, (int) value)
                    : new Manutentionnaire(id, nom, age, dateEntree, (int) value);
            default -> throw new IllegalArgumentException("Type inconnu : " + type);
        };
    }
}