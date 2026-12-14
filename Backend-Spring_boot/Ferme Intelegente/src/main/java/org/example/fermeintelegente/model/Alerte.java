package org.example.fermeintelegente.model;

public class Alerte {
    private String id;
    private String noeudId;
    private String type;
    private String niveau;
    private String message;
    private Long timestamp;

    public Alerte() {}

    public Alerte(String id, String noeudId, String type, String niveau, String message, Long timestamp) {
        this.id = id;
        this.noeudId = noeudId;
        this.type = type;
        this.niveau = niveau;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNoeudId() { return noeudId; }
    public void setNoeudId(String noeudId) { this.noeudId = noeudId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
}