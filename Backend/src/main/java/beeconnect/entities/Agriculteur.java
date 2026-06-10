package beeconnect.entities;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Agriculteur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long agriId;

    private String nom;
    private String adresse;
    private String lignedecontact;
    private String type;
    
	@OneToMany(mappedBy = "agriculteur", cascade = CascadeType.ALL)
	@JsonIgnore
	private List<Annonce> annonces;

	@OneToMany(mappedBy = "agriculteur", cascade = CascadeType.ALL)
	@JsonIgnore
	private List<AnnonceFav> favannonces;
    
	public Long getAgriId() {
		return agriId;
	}
	public void setAgriId(Long userId) {
		this.agriId = userId;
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
