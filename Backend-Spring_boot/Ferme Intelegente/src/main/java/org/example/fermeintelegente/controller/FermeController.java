package org.example.fermeintelegente.controller;

import org.example.fermeintelegente.model.Alerte;
import org.example.fermeintelegente.model.EtatActionneurs;
import org.example.fermeintelegente.model.Mesure;
import org.example.fermeintelegente.service.AutomatisationService;
import org.example.fermeintelegente.service.XmlService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/ferme")
public class FermeController {

    private final AutomatisationService automatisationService;
    private final XmlService xmlService;

    public FermeController(AutomatisationService automatisationService, XmlService xmlService) {
        this.automatisationService = automatisationService;
        this.xmlService = xmlService;
    }

    @GetMapping("/mesures")
    public ResponseEntity<List<Mesure>> getMesures() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(automatisationService.getToutesLesMesures());
    }

    @PostMapping("/mesures")
    public ResponseEntity ajouterMesure(@RequestBody Mesure mesure)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(automatisationService.traiterNouvelleMesure(mesure));
    }

    @GetMapping("/alertes")
    public ResponseEntity<List<Alerte>> getAlertes() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(automatisationService.getToutesLesAlertes());
    }

    @GetMapping("/etats/{noeudId}")
    public ResponseEntity<EtatActionneurs> getEtat(@PathVariable String noeudId)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(automatisationService.getEtatNoeud(noeudId));
    }

    @PutMapping("/etats/{noeudId}")
    public ResponseEntity<EtatActionneurs> updateEtat(
            @PathVariable String noeudId,
            @RequestBody Map<String, Object> body) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(automatisationService.updateActionneur(noeudId, body));
    }

    @GetMapping(value = "/xml/exemple", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> telechargerExempleXml() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=exemple-ferme.xml")
                .body(xmlService.getExempleXml());
    }

    @GetMapping(value = "/xml/schema", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> telechargerSchemaXsd() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=schema-ferme.xsd")
                .body(xmlService.getSchemaXsd());
    }

    @PostMapping(value = "/xml/valider", consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_PLAIN_VALUE})
    public ResponseEntity validerXml(@RequestBody String xmlContent) {
        try {
            xmlService.validerXml(xmlContent);
            return ResponseEntity.ok(Map.of("valide", true, "message", "Document XML valide selon le schéma XSD."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("valide", false, "message", e.getMessage()));
        }
    }
    public String exporterXmlNoeud(String noeudId, java.util.List<org.example.fermeintelegente.model.Mesure> mesures) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<ferme noeudId=\"").append(escapeXml(noeudId)).append("\">\n");

        if (mesures != null) {
            for (org.example.fermeintelegente.model.Mesure m : mesures) {
                if (m == null) continue;
                if (noeudId != null && m.getNoeudId() != null && !noeudId.equalsIgnoreCase(m.getNoeudId())) {
                    continue;
                }
                sb.append("    <mesure>\n");
                sb.append("        <zone>").append(escapeXml(m.getZone() != null ? m.getZone() : "ZONE-1")).append("</zone>\n");
                sb.append("        <temperature>").append(m.getTemperature() != null ? m.getTemperature() : 0.0).append("</temperature>\n");
                sb.append("        <humiditeSol>").append(m.getHumiditeSol() != null ? m.getHumiditeSol() : 0.0).append("</humiditeSol>\n");
                sb.append("        <luminosite>").append(m.getLuminosite() != null ? m.getLuminosite() : 0.0).append("</luminosite>\n");
                sb.append("        <son>").append(m.getSon() != null ? m.getSon() : 0.0).append("</son>\n");
                sb.append("    </mesure>\n");
            }
        }

        sb.append("</ferme>\n");
        return sb.toString();
    }

    private String escapeXml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
    @GetMapping(value = "/export-xml/{noeudId}", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> exporterXml(@PathVariable String noeudId)
            throws ExecutionException, InterruptedException {
        List<Mesure> mesures = automatisationService.getToutesLesMesures();
        String xml = xmlService.exporterXmlNoeud(noeudId, mesures);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=export-" + noeudId + ".xml")
                .body(xml);
    }
    @GetMapping(value = "/xsd", produces = "application/xml; charset=UTF-8")
    public ResponseEntity<String> telechargerXsd() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=schema-ferme.xsd")
                .body(xmlService.getSchemaXsd());
    }

    @GetMapping(value = "/exemple-xml", produces = "application/xml; charset=UTF-8")
    public ResponseEntity<String> telechargerExempleXmlDirect() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=exemple-ferme.xml")
                .body(xmlService.getExempleXml());
    }
}