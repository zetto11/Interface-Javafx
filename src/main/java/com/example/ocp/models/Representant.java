package com.example.ocp.models;

public class Representant extends Employe {

    private double chiffreAffaire;

    public Representant(int id, String nom, int age, String dateEntree, double chiffreAffaire) {
        super(id, nom, age, dateEntree);
        this.chiffreAffaire = chiffreAffaire;
    }

    @Override
    public double calculerSalaire() {
        return 8000 + (0.2 * chiffreAffaire);
    }
}

