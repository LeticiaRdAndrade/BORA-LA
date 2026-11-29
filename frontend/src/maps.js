export function linkMaps(lugar) {
  const destino = lugar.endereco ? `${lugar.nome}, ${lugar.endereco}` : `${lugar.lat},${lugar.lng}`;
  return "https://www.google.com/maps/dir/?api=1&destination=" + encodeURIComponent(destino);
}
