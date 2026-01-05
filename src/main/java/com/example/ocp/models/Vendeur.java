package com.example.ocp.models;

public class Vendeur extends Employe {

    private double chiffreAffaire;

    public Vendeur(int id, String nom, int age, String dateEntree, double chiffreAffaire) {
        super(id, nom, age, dateEntree);
        this.chiffreAffaire = chiffreAffaire;
    }

    @Override
    public double calculerSalaire() {
        return 4000 + (0.2 * chiffreAffaire);
    }
}

