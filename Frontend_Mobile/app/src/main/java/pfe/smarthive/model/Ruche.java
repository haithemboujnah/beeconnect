package pfe.smarthive.model;

import java.util.List;

public class Ruche {
    private Long rucheId;
    private String nom;
    private String dateinstalation;
    private String etat;
    private Apiculteur apiculteur;
    private List<Capteur> capteurs;

    public Ruche(String nom, String dateinstalation, String etat) {
        this.nom = nom;
        this.dateinstalation = dateinstalation;
        this.etat = etat;
    }

    public Long getRucheId() {
        return rucheId;
    }

    public void setRucheId(Long rucheId) {
        this.rucheId = rucheId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDateinstalation() {
        return dateinstalation;
    }

    public void setDateinstalation(String dateinstalation) {
        this.dateinstalation = dateinstalation;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public Apiculteur getApiculteur() {
        return apiculteur;
    }

    public void setApiculteur(Apiculteur apiculteur) {
        this.apiculteur = apiculteur;
    }

    public List<Capteur> getCapteurs() {
        return capteurs;
    }

    public void setCapteurs(List<Capteur> capteurs) {
        this.capteurs = capteurs;
    }
}
