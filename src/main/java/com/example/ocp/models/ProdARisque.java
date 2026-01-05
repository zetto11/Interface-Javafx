package com.example.ocp.models;

public class ProdARisque extends Producteur {

    private static final double PRIME_RISQUE = 2000;

    public ProdARisque(int id, String nom, int age, String dateEntree, int nombreUnites) {
        super(id, nom, age, dateEntree, nombreUnites);
    }

    @Override
    public double calculerSalaire() {
        return super.calculerSalaire() + PRIME_RISQUE;
    }
}
