# Prompt para Claude Code — Mapa en vista satélite (solo mis marcadores de la API)

## Contexto

En mi app de mapa turístico de Quevedo quiero que el mapa se vea como una **imagen
satelital** (como Google Earth), SIN los negocios ni etiquetas que Google Maps pinta
por defecto (tipo "AKI Quevedo", "KFC", etc.). En la vista satélite pura, Google ya
no muestra esos POI, así que en el mapa solo quedarían **mis marcadores** (los que
cargo desde la API del municipio) y el círculo del radio.

## Cambio único que necesito

En `onMapReady`, después de tener listo el `GoogleMap`, cambia el tipo de mapa a
satélite:

```java
mMap.setMapType(com.google.android.gms.maps.GoogleMap.MAP_TYPE_SATELLITE);
```

## Requisitos

- Deja activados los controles de zoom que ya tengo
  (`mMap.getUiSettings().setZoomControlsEnabled(true);`).
- Mis marcadores (los de `addMarker` desde la API), el círculo rojo del radio y el
  filtrado por radio deben seguir funcionando exactamente igual, solo encima de la
  imagen satelital.
- No toques el layout, ni Volley, ni el resto de la lógica.
- Si ya tenía aplicado un estilo de POI (`map_style.json`), déjalo o quítalo: en
  satélite no hace falta, pero no debe causar error.

## Nota

Si en vez de satélite puro quisiera ver también los nombres de calles sobre la imagen,
avísame y usamos `MAP_TYPE_HYBRID` en su lugar (aunque ese sí muestra algunas
etiquetas). Por defecto quiero **`MAP_TYPE_SATELLITE`** (imagen limpia).

Muéstrame solo el bloque que modificaste.
