import path from 'path';
import { fileURLToPath } from 'url';

let __filename = fileURLToPath(import.meta.url);
let __dirname = path.dirname(__filename);

let escapeXml = (val) =>
  String(val ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');

let extraireBalise = (xml = '', balise = '') => {
  let match = xml.match(new RegExp(`<${balise}>([\\s\\S]*?)</${balise}>`, 'i'));
  return match ? match[1].trim() : null;
};

let genererXmlRapport = (deviceId = 'NODE-01', etat = {}) => `<?xml version="1.0" encoding="UTF-8"?>
<rapportFerme horodatage="${escapeXml(new Date().toISOString())}">
  <noeud>
    <deviceId>${escapeXml(deviceId)}</deviceId>
    <zone>${escapeXml(etat.zone || 'ZONE-1')}</zone>
  </noeud>
  <capteurs>
    <humiditeSol>${escapeXml(etat.humiditeSol ?? 0)}</humiditeSol>
    <luminosite>${escapeXml(etat.luminosite ?? 0)}</luminosite>
  </capteurs>
  <actionneurs>
    <irrigationActive>${Boolean(etat.irrigationActive)}</irrigationActive>
    <eclairageActif>${Boolean(etat.eclairageActif)}</eclairageActif>
  </actionneurs>
</rapportFerme>`;

let parserXmlMesure = (xmlContent = '') => {
  let deviceId = extraireBalise(xmlContent, 'deviceId') || 'NODE-01';
  let zone = extraireBalise(xmlContent, 'zone') || 'ZONE-1';
  let humRaw = extraireBalise(xmlContent, 'humiditeSol');
  let lumRaw = extraireBalise(xmlContent, 'luminosite');

  return {
    deviceId,
    zone,
    humiditeSol: humRaw !== null ? Number(humRaw) : null,
    luminosite: lumRaw !== null ? Number(lumRaw) : null
  };
};

let getXsdFilePath = () => path.join(__dirname, '../xml/ferme.xsd');

export { genererXmlRapport, parserXmlMesure, getXsdFilePath };