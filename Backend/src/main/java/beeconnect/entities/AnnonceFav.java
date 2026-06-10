package beeconnect.entities;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity
public class AnnonceFav {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long annfavId;
    private Long annonceid;
	private String image;
	private String title;
	private String description;
	private String date;
	
	@ManyToOne(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinColumn(name = "apiculteur_id")
    private Apiculteur apiculteur;
	
	@ManyToOne(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinColumn(name = "agriculteur_id")
    private Agriculteur agriculteur;

	public Long getAnnfavId() { 
		return annfavId;
	}

	public void setAnnfavId(Long annfavId) { 
		this.annfavId = annfavId;
	}
	

	public Long getAnnonceid() {
		return annonceid;
	}

	public void setAnnonceid(Long annonceid) {
		this.annonceid = annonceid;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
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
