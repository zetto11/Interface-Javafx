package com.example.ocp.models;

public class Producteur extends Employe {

    private int nombreUnites;

    public Producteur(int id, String nom, int age, String dateEntree, int nombreUnites) {
        super(id, nom, age, dateEntree);
        this.nombreUnites = nombreUnites;
    }

    @Override
    public double calculerSalaire() {
        return nombreUnites * 5;
    }
}

