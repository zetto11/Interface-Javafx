package com.example.ocp.models;

public class ManuARisque extends Manutentionnaire {

    public ManuARisque(int id, String nom, int age, String dateEntree, int heures) {
        super(id, nom, age, dateEntree, heures);
    }

    @Override
    public double calculerSalaire() {
        return super.calculerSalaire() + 2000;
    }
}
