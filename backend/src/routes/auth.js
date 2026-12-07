import express from 'express';
import jwt from 'jsonwebtoken';
import { getFirestore } from 'firebase-admin/firestore';

let router = express.Router();
let db = getFirestore();

router.post('/register', async (req, res) => {
  let { nom, email, password } = req.body;

  if (!email || !password) {
    return res.status(400).json({ message: 'Email et mot de passe requis' });
  }

  try {
    let existing = await db.collection('utilisateurs_ferme').where('email', '==', email).get();
    if (!existing.empty) {
      return res.status(409).json({ message: 'Cet email est déjà enregistré' });
    }

    let userDoc = {
      nom: nom || 'Opérateur Ferme',
      email,
      password, // Astuce : vous pourrez hacher le mot de passe avec bcrypt ensuite
      role: 'OPERATEUR_FERME',
      createdAt: new Date().toISOString()
    };

    let docRef = await db.collection('utilisateurs_ferme').add(userDoc);
    let secret = process.env.JWT_SECRET || 'ferme_intelligente_secret_dev';
    let payload = {
      id: docRef.id,
      nom: userDoc.nom,
      email: userDoc.email,
      role: userDoc.role
    };

    let token = jwt.sign(payload, secret, { expiresIn: '24h' });

    res.status(201).json({
      token,
      user: payload
    });
  } catch (err) {
    res.status(500).json({ message: 'Erreur lors de l’inscription' });
  }
});

router.post('/login', async (req, res) => {
  let { email, password } = req.body;

  if (!email || !password) {
    return res.status(400).json({ message: 'Email et mot de passe requis' });
  }

  let secret = process.env.JWT_SECRET || 'ferme_intelligente_secret_dev';
  let adminEmail = process.env.ADMIN_EMAIL || 'admin@ferme.ma';
  let adminPassword = process.env.ADMIN_PASSWORD || 'Ferme123!';

  // Compte opérateur par défaut
  if (email === adminEmail && password === adminPassword) {
    let payload = {
      nom: 'Administrateur Ferme',
      email,
      role: 'OPERATEUR_FERME'
    };
    let token = jwt.sign(payload, secret, { expiresIn: '24h' });
    return res.json({ token, user: payload });
  }

  // Sinon vérification dans Firestore
  try {
    let snap = await db.collection('utilisateurs_ferme').where('email', '==', email).get();
    if (snap.empty) {
      return res.status(401).json({ message: 'Identifiants incorrects' });
    }

    let doc = snap.docs[0];
    let data = doc.data();

    if (data.password !== password) {
      return res.status(401).json({ message: 'Identifiants incorrects' });
    }

    let payload = {
      id: doc.id,
      nom: data.nom || 'Opérateur Ferme',
      email: data.email,
      role: data.role || 'OPERATEUR_FERME'
    };
    let token = jwt.sign(payload, secret, { expiresIn: '24h' });

    res.json({ token, user: payload });
  } catch (err) {
    res.status(500).json({ message: 'Erreur serveur lors de la connexion' });
  }
});

export default router;