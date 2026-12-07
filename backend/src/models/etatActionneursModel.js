let construireEtatActionneurs = ({
  deviceId = 'NODE-01',
  zone = 'ZONE-1',
  humiditeSol = null,
  luminosite = null,
  irrigationActive = false,
  eclairageActif = false,
  updatedAt
} = {}) => ({
  deviceId,
  zone,
  humiditeSol,
  luminosite,
  irrigationActive: Boolean(irrigationActive),
  eclairageActif: Boolean(eclairageActif),
  updatedAt
});

export { construireEtatActionneurs };