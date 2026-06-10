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
public class Apiculteur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long apiId;

    private String nom;
    private String prenom;
    private String numero;
    private Boolean status;
    
	@OneToMany(mappedBy = "apiculteur", cascade = CascadeType.ALL)
	@JsonIgnore
	private List<Ruche> ruches;
	
	@OneToMany(mappedBy = "apiculteur", cascade = CascadeType.ALL)
	@JsonIgnore
	private List<AnnonceFav> favannonces;
	
	@OneToMany(mappedBy = "apiculteur", cascade = CascadeType.ALL)
	private List<Notification> notifications;
    
	public Long getApiId() {
		return apiId;
	}
	public void setApiId(Long userId) {
		this.apiId = userId;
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

	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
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

