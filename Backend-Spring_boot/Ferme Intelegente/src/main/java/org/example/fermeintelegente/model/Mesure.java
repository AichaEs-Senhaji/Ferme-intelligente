package org.example.fermeintelegente.model;

public class MesureCapteur {

    private String id;
    private String capteurId;
    private double humidite;
    private double luminosite;
    private Double temperature;
    private long timestamp;

    public MesureCapteur() {
    }

    public MesureCapteur(String id, String capteurId, double humidite, double luminosite, Double temperature, long timestamp) {
        this.id = id;
        this.capteurId = capteurId;
        this.humidite = humidite;
        this.luminosite = luminosite;
        this.temperature = temperature;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCapteurId() {
        return capteurId;
    }

    public void setCapteurId(String capteurId) {
        this.capteurId = capteurId;
    }

    public double getHumidite() {
        return humidite;
    }

    public void setHumidite(double humidite) {
        this.humidite = humidite;
    }

    public double getLuminosite() {
        return luminosite;
    }

    public void setLuminosite(double luminosite) {
        this.luminosite = luminosite;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}