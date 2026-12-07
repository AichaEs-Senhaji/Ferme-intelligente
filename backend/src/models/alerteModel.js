let construireAlerte = ({
  deviceId = 'NODE-01',
  mesureId = null,
  type,
  message,
  createdAt
} = {}) => ({
  deviceId,
  mesureId,
  type,
  message,
  createdAt
});

export { construireAlerte };