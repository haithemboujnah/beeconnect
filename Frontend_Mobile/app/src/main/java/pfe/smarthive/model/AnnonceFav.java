package pfe.smarthive.model;

public class AnnonceFav {
    private Long annfavId;
    private Long annonceid;
    private String image;
    private String title;
    private String description;
    private String date;
    private Apiculteur apiculteur;

    private Agriculteur agriculteur;
    public AnnonceFav(Long annonceid, String image, String title, String description, String date) {
        this.annonceid = annonceid;
        this.image = image;
        this.title = title;
        this.description = description;
        this.date = date;
    }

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
