package model;

import mg.myspringmvc.annotation.Controller;

@Controller
public class Personne {
    String nom;
    String prenom;

    // obligatoire pour @RequestParam : le framework cree un objet vide, puis appelle les setters
    public Personne() {
    }

    public Personne(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }
}
