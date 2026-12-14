package org.example.fermeintelegente.model;

public class Mesure {
    private String id;
    private String noeudId;
    private String zone;
    private Double temperature;
    private Double humiditeSol;
    private Double luminosite;
    private Double son;
    private Long timestamp;

    public Mesure() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNoeudId() { return noeudId; }
    public void setNoeudId(String noeudId) { this.noeudId = noeudId; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }

    public Double getHumiditeSol() { return humiditeSol; }
    public void setHumiditeSol(Double humiditeSol) { this.humiditeSol = humiditeSol; }

    public Double getLuminosite() { return luminosite; }
    public void setLuminosite(Double luminosite) { this.luminosite = luminosite; }

    public Double getSon() { return son; }
    public void setSon(Double son) { this.son = son; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
}