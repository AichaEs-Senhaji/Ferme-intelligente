package org.example.fermeintelegente.model;

public class EtatActionneurs {
    private String noeudId;
    private boolean irrigation;
    private boolean eclairage;
    private boolean ventilation;
    private Long updatedAt;

    public EtatActionneurs() {}

    public EtatActionneurs(String noeudId, boolean irrigation, boolean eclairage, boolean ventilation, Long updatedAt) {
        this.noeudId = noeudId;
        this.irrigation = irrigation;
        this.eclairage = eclairage;
        this.ventilation = ventilation;
        this.updatedAt = updatedAt;
    }

    public String getNoeudId() { return noeudId; }
    public void setNoeudId(String noeudId) { this.noeudId = noeudId; }

    public boolean isIrrigation() { return irrigation; }
    public void setIrrigation(boolean irrigation) { this.irrigation = irrigation; }

    public boolean isEclairage() { return eclairage; }
    public void setEclairage(boolean eclairage) { this.eclairage = eclairage; }

    public boolean isVentilation() { return ventilation; }
    public void setVentilation(boolean ventilation) { this.ventilation = ventilation; }

    public Long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Long updatedAt) { this.updatedAt = updatedAt; }
}
