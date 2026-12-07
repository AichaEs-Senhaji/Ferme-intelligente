let construireMesure = (body = {}, source = 'API') => {
  let { deviceId = 'NODE-01', zone = 'ZONE-1', humiditeSol, luminosite } = body;

  let humNum =
    humiditeSol !== undefined && humiditeSol !== null && humiditeSol !== ''
      ? Number(humiditeSol)
      : null;

  let lumNum =
    luminosite !== undefined && luminosite !== null && luminosite !== ''
      ? Number(luminosite)
      : null;

  return {
    deviceId: String(deviceId).trim(),
    zone: String(zone).trim(),
    humiditeSol: humNum !== null && !Number.isNaN(humNum) ? humNum : null,
    luminosite: lumNum !== null && !Number.isNaN(lumNum) ? lumNum : null,
    source
  };
};

export { construireMesure };