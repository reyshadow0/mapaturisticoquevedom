# Mapa Turístico de Quevedo

App Android (Java) que muestra en un mapa satelital los lugares turísticos de Quevedo,
cargados desde la API del municipio, con filtro por categoría, subcategoría y radio.

## Configuración necesaria antes de compilar

Este repositorio **no incluye** la API key de Google Maps ni la URL del servidor del
municipio (se dejaron vacías intencionalmente). Debes completarlas localmente:

### 1. API key de Google Maps

En `gradle.properties`, agrega tu key (Google Cloud Console, con la API de Maps SDK for
Android habilitada):

```properties
MAPS_API_KEY=tu_api_key_aqui
```

### 2. URL de la API del municipio

En `app/src/main/java/com/example/mapaturisticoquevedo/network/Constants.java`, define
la URL base del servidor:

```java
private static final String BASE_URL = "http://tu-servidor/turismo10022025";
```

Sin estos dos valores, el mapa no cargará el tile de Google Maps ni los lugares/
categorías/subcategorías.

## Stack

- Java, Android SDK (compileSdk/targetSdk 36, minSdk 24)
- Google Maps SDK for Android
- Volley (llamadas HTTP)