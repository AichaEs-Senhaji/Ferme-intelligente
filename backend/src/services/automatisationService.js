import { db, FieldValue } from '../config/db.js';
import { construireEtatActionneurs } from '../models/etatActionneursModel.js';
import { construireAlerte } from '../models/alerteModel.js';

let SEUIL_HUMIDITE_MIN = Number(process.env.SEUIL_HUMIDITE_MIN || 35);
let SEUIL_LUMINOSITE_MIN = Number(process.env.SEUIL_LUMINOSITE_MIN || 250);

let analyserEtAutomatiser = async (mesureId, mesure = {}) => {
  let deviceId = mesure.deviceId || 'NODE-01';
  let etatRef = db.collection('actionneurs_etats').doc(deviceId);
  let alertesRef = db.collection('systeme_alertes');

  let etatDoc = await etatRef.get();
  let etatExistant = etatDoc.exists ? etatDoc.data() : {};

  let irrigationActive = Boolean(etatExistant.irrigationActive);
  let eclairageActif = Boolean(etatExistant.eclairageActif);
  let alertes = [];

  if (typeof mesure.humiditeSol === 'number') {
    if (mesure.humiditeSol < SEUIL_HUMIDITE_MIN) {
      irrigationActive = true;
      alertes.push({
        type: 'IRRIGATION_ACTIVEE',
        message: `Humidité sol basse (${mesure.humiditeSol}% < ${SEUIL_HUMIDITE_MIN}%) -> Irrigation activée`
      });
    } else {
      irrigationActive = false;
    }
  }

  if (typeof mesure.luminosite === 'number') {
    if (mesure.luminosite < SEUIL_LUMINOSITE_MIN) {
      eclairageActif = true;
      alertes.push({
        type: 'ECLAIRAGE_ACTIVE',
        message: `Luminosité faible (${mesure.luminosite} lux < ${SEUIL_LUMINOSITE_MIN} lux) -> Éclairage allumé`
      });
    } else {
      eclairageActif = false;
    }
  }

  let etatPayload = construireEtatActionneurs({
    deviceId,
    zone: mesure.zone || etatExistant.zone || 'ZONE-1',
    humiditeSol: mesure.humiditeSol ?? etatExistant.humiditeSol ?? null,
    luminosite: mesure.luminosite ?? etatExistant.luminosite ?? null,
    irrigationActive,
    eclairageActif,
    updatedAt: FieldValue.serverTimestamp()
  });

  await etatRef.set(etatPayload, { merge: true });

  await Promise.all(
    alertes.map(({ type, message }) =>
      alertesRef.add(
        construireAlerte({
          deviceId,
          mesureId,
          type,
          message,
          createdAt: FieldValue.serverTimestamp()
        })
      )
    )
  );

  return { etat: etatPayload, alertes };
};

let demarrerEcouteCapteurs = () => {
  let debut = new Date();
  let traites = new Set();

  console.log('Écoute temps réel Firestore active sur capteurs_mesures');

  return db
    .collection('capteurs_mesures')
    .where('createdAt', '>=', debut)
    .onSnapshot(
      (snapshot) => {
        snapshot.docChanges().forEach(async (change) => {
          if (change.type === 'added') {
            let { id } = change.doc;
            if (traites.has(id)) return;
            traites.add(id);

            try {
              await analyserEtAutomatiser(id, change.doc.data());
            } catch (err) {
              console.error('Erreur analyse mesure Firestore:', err.message);
            }
          }
        });
      },
      (err) => {
        console.error('Erreur onSnapshot capteurs_mesures:', err.message);
      }
    );
};

export { analyserEtAutomatiser, demarrerEcouteCapteurs };