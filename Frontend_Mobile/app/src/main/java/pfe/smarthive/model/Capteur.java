package pfe.smarthive.model;

public class Capteur {
    private Long capId;
    private Double weight;
    private Double temperature;
    private int mouvement;
    private Double humidity;
    private int flamme;
    private String position;
    private String temp;
    private Ruche ruche;

    public Capteur(Double weight, Double temperature, int mouvement, Double humidity, int flamme,String position, String temp) {
        this.weight = weight;
        this.temperature = temperature;
        this.mouvement = mouvement;
        this.humidity = humidity;
        this.flamme = flamme;
        this.position =position;
        this.temp = temp;
    }

    public Long getCapId() {
        return capId;
    }

    public void setCapId(Long capId) {
        this.capId = capId;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public int getMouvement() {
        return mouvement;
    }

    public void setMouvement(int mouvement) {
        this.mouvement = mouvement;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public int getFlamme() {
        return flamme;
    }

    public void setFlamme(int flamme) {
        this.flamme = flamme;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getTemp() {
        return temp;
    }

    public void setTemp(String temp) {
        this.temp = temp;
    }

    public Ruche getRuche() {
        return ruche;
    }

    public void setRuche(Ruche ruche) {
        this.ruche = ruche;
    }
}
