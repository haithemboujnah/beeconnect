package pfe.smarthive.model;

import java.io.Serializable;
import java.util.List;

public class Agriculteur implements Serializable {

    private Long agriId;
    private String nom;
    private String adresse;
    private String lignedecontact;
    private String type;
    private List<User> users;

    private List<Annonce> annonces;

    public Agriculteur(Long agriId, String nom, String adresse,String lignedecontact, String type) {
        this.agriId = agriId;
        this.nom = nom;
        this.adresse = adresse;
        this.lignedecontact = lignedecontact;
        this.type = type;
    }


    public Long getAgriId() {
        return agriId;
    }

    public void setAgriId(Long agriId) {
        this.agriId = agriId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public List<Annonce> getAnnonces() {
        return annonces;
    }

    public void setAnnonces(List<Annonce> annonces) {
        this.annonces = annonces;
    }

    public String getLignedecontact() {
        return lignedecontact;
    }

    public void setLignedecontact(String lignedecontact) {
        this.lignedecontact = lignedecontact;
    }
}
