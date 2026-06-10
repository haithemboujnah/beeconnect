package pfe.smarthive.model;

import java.io.Serializable;

public class User implements Serializable {
    private Long id;
    private String email;
    private String password;
    private Apiculteur apiculteur;
    private Agriculteur agriculteur;

    public User(Long id, String email, String password, Apiculteur apiculteur, Agriculteur agriculteur) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.apiculteur = apiculteur;
        this.agriculteur = agriculteur;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Apiculteur getApiculteur() {
        return apiculteur;
    }

    public void setApiculteur(Apiculteur apiculteur) {
        this.apiculteur = apiculteur;
    }

    public Agriculteur getAgriculteur() {
        return agriculteur;
    }

    public void setAgriculteur(Agriculteur agriculteur) {
        this.agriculteur = agriculteur;
    }
}