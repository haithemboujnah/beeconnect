package pfe.smarthive.model;

import com.google.gson.annotations.SerializedName;

public class Feed {

    @SerializedName("field1")
    private Double temperature;

    @SerializedName("field2")
    private Double humidity;

    @SerializedName("field3")
    private int mouvement;

    @SerializedName("field4")
    private int flamme;

        @SerializedName("field5")
        private String position;

        @SerializedName("field6")
        private Double weight;



    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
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

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public int getMouvement() {
        return mouvement;
    }

    public void setMouvement(int mouvement) {
        this.mouvement = mouvement;
    }

    public int getFlamme() {
        return flamme;
    }

    public void setFlamme(int flamme) {
        this.flamme = flamme;
    }
}