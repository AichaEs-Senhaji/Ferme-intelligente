package org.example.fermeintelegente.service;

import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.StringReader;

@Service
public class XmlService {

    public String getExempleXml() {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <ferme noeudId="NODE-01">
                    <mesure>
                        <zone>ZONE-1</zone>
                        <temperature>28.0</temperature>
                        <humiditeSol>25.0</humiditeSol>
                        <luminosite>120.0</luminosite>
                        <son>55.0</son>
                    </mesure>
                </ferme>
                """;
    }

    public String getSchemaXsd() {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                    <xs:element name="ferme">
                        <xs:complexType>
                            <xs:sequence>
                                <xs:element name="mesure" maxOccurs="unbounded">
                                    <xs:complexType>
                                        <xs:sequence>
                                            <xs:element name="zone" type="xs:string"/>
                                            <xs:element name="temperature" type="xs:decimal"/>
                                            <xs:element name="humiditeSol" type="xs:decimal"/>
                                            <xs:element name="luminosite" type="xs:decimal"/>
                                            <xs:element name="son" type="xs:decimal"/>
                                        </xs:sequence>
                                    </xs:complexType>
                                </xs:element>
                            </xs:sequence>
                            <xs:attribute name="noeudId" type="xs:string" use="required"/>
                        </xs:complexType>
                    </xs:element>
                </xs:schema>
                """;
    }

    public void validerXml(String xmlContent) throws SAXException, IOException {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = factory.newSchema(new StreamSource(new StringReader(getSchemaXsd())));
        Validator validator = schema.newValidator();
        validator.validate(new StreamSource(new StringReader(xmlContent)));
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
}