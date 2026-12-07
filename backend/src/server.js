import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import fermeRoutes from './routes/ferme.js';
import { demarrerEcouteCapteurs } from './services/automatisationService.js';
import authRoutes from './routes/auth.js';
import { verifierToken } from './middleware/authMiddleware.js';

dotenv.config();

let app = express();
let PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

app.get('/', (req, res) => {
  res.json({ message: 'API Ferme Intelligente opérationnelle (ES6)' });
});
// Route publique de connexion
app.use('/api/auth', authRoutes);

// Routes de la ferme protégées par JWT
app.use('/api/ferme', verifierToken, fermeRoutes);

app.use('/api/ferme', fermeRoutes);

app.listen(PORT, () => {
  console.log(`Serveur démarré sur http://localhost:${PORT}`);
  demarrerEcouteCapteurs();
});