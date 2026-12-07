import express from 'express';
import { db, FieldValue } from '../config/db.js';
import { construireMesure } from '../models/mesureModel.js';
import { analyserEtAutomatiser } from '../services/automatisationService.js';
import {
  genererXmlRapport,
  parserXmlMesure,
  getXsdFilePath
} from '../services/xmlService.js';

let router = express.Router();

function normaliserMesure(body, source = 'API') {
  let base = construireMesure(body, source);
  let tempRaw = body?.temperature ?? body?.temp;
  let sonRaw = body?.son ?? body?.niveauSonore ?? body?.bruit;

  return {
    ...base,
    zone: body?.zone || base.zone || 'ZONE-1',
    temperature:
      tempRaw !== undefined && tempRaw !== '' && !Number.isNaN(Number(tempRaw))
        ? Number(tempRaw)
        : (base.temperature ?? 25),
    humidite:
      body?.humidite !== undefined && body?.humidite !== '' && !Number.isNaN(Number(body.humidite))
        ? Number(body.humidite)
        : base.humidite,
    luminosite:
      body?.luminosite !== undefined &&
      body?.luminosite !== '' &&
      !Number.isNaN(Number(body.luminosite))
        ? Number(body.luminosite)
        : base.luminosite,
    son:
      sonRaw !== undefined && sonRaw !== '' && !Number.isNaN(Number(sonRaw))
        ? Number(sonRaw)
        : (base.son ?? 50),
    date: body?.date || new Date().toLocaleString('fr-FR')
  };
}

router.post('/mesures', async (req, res) => {
  try {
    let payload = {
      ...normaliserMesure(req.body, 'API'),
      createdAt: FieldValue.serverTimestamp()
    };

    let docRef = await db.collection('capteurs_mesures').add(payload);
    let { etat } = await analyserEtAutomatiser(docRef.id, payload);

    let deviceId = payload.deviceId || payload.nodeId || 'NODE-01';
    await db
      .collection('actionneurs_etats')
      .doc(deviceId)
      .set(
        {
          temperature: payload.temperature,
          son: payload.son,
          updatedAt: FieldValue.serverTimestamp()
        },
        { merge: true }
      );

    return res.status(201).json({
      id: docRef.id,
      ...payload,
      automatisation: etat
    });
  } catch (err) {
    return res
      .status(500)
      .json({ message: 'Erreur enregistrement mesure', error: err.message });
  }
});

router.get('/mesures', async (req, res) => {
  try {
    let limit = Number(req.query.limit || 20);
    let snap = await db
      .collection('capteurs_mesures')
      .orderBy('createdAt', 'desc')
      .limit(limit)
      .get();

    return res.json(
      snap.docs.map((doc) => {
        let d = doc.data();
        return {
          id: doc.id,
          ...d,
          temperature: d.temperature ?? d.temp ?? null,
          son: d.son ?? d.niveauSonore ?? d.bruit ?? null
        };
      })
    );
  } catch (err) {
    return res
      .status(500)
      .json({ message: 'Erreur lecture mesures', error: err.message });
  }
});

router.get('/etats/:deviceId', async (req, res) => {
  try {
    let { deviceId } = req.params;
    let doc = await db.collection('actionneurs_etats').doc(deviceId).get();

    if (!doc.exists) {
      return res.json({
        deviceId,
        zone: 'ZONE-1',
        irrigationActive: false,
        eclairageActif: false,
        ventilationActive: false,
        temperature: null,
        humiditeSol: null,
        luminosite: null,
        son: null
      });
    }

    let d = doc.data();
    return res.json({
      id: doc.id,
      ...d,
      temperature: d.temperature ?? d.temp ?? null,
      son: d.son ?? d.niveauSonore ?? d.bruit ?? null
    });
  } catch (err) {
    return res
      .status(500)
      .json({ message: 'Erreur lecture états', error: err.message });
  }
});

router.patch('/etats/:deviceId', async (req, res) => {
  try {
    let { deviceId } = req.params;
    let { irrigationActive, eclairageActif, ventilationActive } = req.body;
    let updates = { updatedAt: FieldValue.serverTimestamp() };

    if (typeof irrigationActive === 'boolean') updates.irrigationActive = irrigationActive;
    if (typeof eclairageActif === 'boolean') updates.eclairageActif = eclairageActif;
    if (typeof ventilationActive === 'boolean') updates.ventilationActive = ventilationActive;

    await db
      .collection('actionneurs_etats')
      .doc(deviceId)
      .set(updates, { merge: true });
    let updated = await db.collection('actionneurs_etats').doc(deviceId).get();

    return res.json({ id: updated.id, ...updated.data() });
  } catch (err) {
    return res
      .status(500)
      .json({ message: 'Erreur mise à jour état', error: err.message });
  }
});

router.get('/alertes', async (req, res) => {
  try {
    let limit = Number(req.query.limit || 20);
    let snap = await db
      .collection('systeme_alertes')
      .orderBy('createdAt', 'desc')
      .limit(limit)
      .get();

    return res.json(snap.docs.map((doc) => ({ id: doc.id, ...doc.data() })));
  } catch (err) {
    return res
      .status(500)
      .json({ message: 'Erreur lecture alertes', error: err.message });
  }
});

router.get('/xsd', (req, res) => {
  res.type('application/xml');
  res.sendFile(getXsdFilePath());
});

router.get('/export-xml/:deviceId', async (req, res) => {
  try {
    let deviceId = req.params.deviceId || 'NODE-01';
    let doc = await db.collection('actionneurs_etats').doc(deviceId).get();
    let etat = doc.exists ? doc.data() : {};
    let xml = genererXmlRapport(deviceId, etat);

    res.setHeader('Content-Type', 'application/xml; charset=utf-8');
    res.setHeader(
      'Content-Disposition',
      `attachment; filename="ferme-${deviceId}.xml"`
    );
    return res.send(xml);
  } catch (err) {
    return res
      .status(500)
      .json({ message: 'Erreur export XML', error: err.message });
  }
});

router.post(
  '/import-xml',
  express.text({ type: ['application/xml', 'text/xml', 'text/plain'] }),
  async (req, res) => {
    try {
      let xmlContent = typeof req.body === 'string' ? req.body : req.body?.xml;
      if (!xmlContent) {
        return res.status(400).json({ message: 'Contenu XML manquant' });
      }

      let parsed = parserXmlMesure(xmlContent);
      let payload = {
        ...normaliserMesure(parsed, 'XML'),
        createdAt: FieldValue.serverTimestamp()
      };

      let docRef = await db.collection('capteurs_mesures').add(payload);
      let { etat } = await analyserEtAutomatiser(docRef.id, payload);

      return res.status(201).json({
        message: 'XML importé dans Firestore',
        id: docRef.id,
        automatisation: etat
      });
    } catch (err) {
      return res
        .status(500)
        .json({ message: 'Erreur import XML', error: err.message });
    }
  }
);

export default router;