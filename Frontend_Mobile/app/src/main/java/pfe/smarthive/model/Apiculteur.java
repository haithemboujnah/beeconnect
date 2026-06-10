package pfe.smarthive.model;

import java.io.Serializable;
import java.util.List;

public class Apiculteur implements Serializable {
    private Long apiId;
    private String nom;
    private String prenom;
    private String numero;
    private Boolean status;
    private List<User> users;
    private List<Ruche> ruches;

    public Apiculteur(Long apiId, String nom, String prenom, String numero,Boolean status) {
        this.apiId = apiId;
        this.nom = nom;
        this.prenom = prenom;
        this.numero = numero;
        this.status = status;
    }

    public Long getApiId() {
        return apiId;
    }

    public void setApiId(Long apiId) {
        this.apiId = apiId;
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

    public String getnumero() {
        return numero;
    }

    public void setnumero(String numero) {
        this.numero = numero;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public List<Ruche> getRuches() {
        return ruches;
    }

    public void setRuches(List<Ruche> ruches) {
        this.ruches = ruches;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }
}
