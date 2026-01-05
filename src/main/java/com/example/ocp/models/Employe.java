package com.example.ocp.models;

public abstract class Employe {

    protected int id;
    protected String nom;
    protected int age;
    protected String dateEntree;

    public Employe(int id, String nom, int age, String dateEntree) {
        this.id = id;
        this.nom = nom;
        this.age = age;
        this.dateEntree = dateEntree;
    }

    // Méthode abstraite (polymorphisme)
    public abstract double calculerSalaire();

    public int getId() { return id; }
    public String getNom() { return nom; }
    public int getAge() { return age; }
    public String getDateEntree() { return dateEntree; }
    public void setId (int id) {this.id = id ; }
}