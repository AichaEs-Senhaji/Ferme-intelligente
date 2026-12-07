import { initializeApp, cert, getApps } from 'firebase-admin/app';
import { getFirestore, FieldValue } from 'firebase-admin/firestore';
import dotenv from 'dotenv';
import fs from 'fs';

dotenv.config();

if (!getApps().length) {
  let credPath = process.env.GOOGLE_APPLICATION_CREDENTIALS || './serviceAccountKey.json';
  let serviceAccount = JSON.parse(fs.readFileSync(credPath, 'utf8'));

  initializeApp({
    credential: cert(serviceAccount)
  });
}

let db = getFirestore();

export { db, FieldValue };