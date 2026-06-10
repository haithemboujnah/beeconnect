package beeconnect.entities;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

@Entity
public class Ruche {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rucheId;
    private String nom;
    private String dateinstalation;
    private String etat;
    
	@ManyToOne(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinColumn(name = "apiculteur_id")
    private Apiculteur apiculteur;

	@OneToMany(mappedBy = "ruche", cascade = CascadeType.ALL)
	private List<Capteur> capteurs;
	
	@OneToMany(mappedBy = "ruche", cascade = CascadeType.ALL)
	private List<Notes> notes;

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


	public Apiculteur getApiculteur() {
		return apiculteur;
	}


	public void setApiculteur(Apiculteur apiculteur) {
		this.apiculteur = apiculteur;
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


	public List<Capteur> getCapteurs() {
		return capteurs;
	}


	public void setCapteurs(List<Capteur> capteurs) {
		this.capteurs = capteurs;
	}
	
}
