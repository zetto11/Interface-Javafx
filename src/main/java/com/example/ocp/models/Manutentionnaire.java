package com.example.ocp.models;

public class Manutentionnaire extends Employe {

    private int heuresTravaillees;

    public Manutentionnaire(int id, String nom, int age, String dateEntree, int heuresTravaillees) {
        super(id, nom, age, dateEntree);
        this.heuresTravaillees = heuresTravaillees;
    }

    @Override
    public double calculerSalaire() {
        return heuresTravaillees * 65;
    }
}

