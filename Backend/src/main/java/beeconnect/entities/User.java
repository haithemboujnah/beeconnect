package beeconnect.entities;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String password;
    
	@ManyToOne
    @JoinColumn(name = "apiculteur_id")
    private Apiculteur apiculteur;

	@ManyToOne
    @JoinColumn(name = "agriculteur_id")
    private Agriculteur agriculteur;
	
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

