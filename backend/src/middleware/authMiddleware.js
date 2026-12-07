import jwt from 'jsonwebtoken';

let verifierToken = (req, res, next) => {
  let authHeader = req.headers.authorization;

  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({
      message: 'Accès refusé : token JWT manquant ou invalide'
    });
  }

  let token = authHeader.split(' ')[1];

  try {
    let secret = process.env.JWT_SECRET || 'ferme_intelligente_secret_dev';
    let decoded = jwt.verify(token, secret);
    req.user = decoded;
    next();
  } catch (err) {
    return res.status(401).json({
      message: 'Token JWT expiré ou invalide'
    });
  }
};

export { verifierToken };