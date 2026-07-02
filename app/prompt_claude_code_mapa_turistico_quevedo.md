# Prompt para Claude Code — App "Mapa Turístico Quevedo"

> Antes de ejecutar: reemplaza los `<<PLACEHOLDERS>>` (API key y URLs de
> categoría/subcategoría). La URL del listado principal ya viene puesta.

---

## Rol y objetivo

Eres un desarrollador Android senior. Construye una app en **Java** (Android Studio)
que muestre en un **mapa de Google** los lugares turísticos de Quevedo, obtenidos
desde un web service, con **filtros por Categoría y Subcategoría** y **radio de
búsqueda**. El consumo de todas las APIs debe hacerse con **Google Volley** (NO uses
`AsyncTask` ni la clase `WebService` de las diapositivas de clase).

Namespace / applicationId: `com.example.mapaturisticoquevedo`.

## Stack y dependencias

Añade al módulo `app` (mantén el estilo de version catalog `libs.*` que ya uso, pero
si es más simple, agrégalas directamente):

```gradle
implementation 'com.google.android.gms:play-services-maps:18.2.0'
implementation 'com.google.android.gms:play-services-location:21.3.0'
implementation 'com.android.volley:volley:1.2.1'
implementation 'com.google.android.material:material:1.12.0'
```

**Importante sobre mi `build.gradle` actual:** tengo `minSdk 37`, lo cual es un error
(ningún dispositivo real lo soporta). **Bájalo a `minSdk 24`** y deja `compileSdk`/
`targetSdk` en la última estable (35). No uses `applicationId` distinto al mío.

## Configuración

En `AndroidManifest.xml`, dentro de `<application>`:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="<<PEGAR_API_KEY_DE_GOOGLE_MAPS>>"/>
```

Permisos (antes de `<application>`):

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.INTERNET" />
```

## APIs a consumir (todas con Volley)

1. **Listado de lugares (mapa)** — ya conocida por la clase:
   ```
   https://turismoquevedo.com/lugar_turistico/json_getlistadoMapa?lat={lat}&lng={lng}&radio={radio}
   ```
   Respuesta: objeto JSON con arreglo `"data"`. Cada elemento trae al menos
   `lat`, `lng`, `nombre` (parsea de forma defensiva: si vienen `categoria`,
   `subcategoria`, `descripcion`, `direccion`, úsalos en el InfoWindow).

2. **Categorías:**
   ```
   <<PEGAR_URL_API_CATEGORIAS>>
   ```

3. **Subcategorías** (dependen de la categoría seleccionada; probablemente reciba
   un parámetro tipo `?categoria={id}`):
   ```
   <<PEGAR_URL_API_SUBCATEGORIAS>>
   ```

Para categorías/subcategorías asume también un envoltorio `{"data":[{...}]}` con al
menos `id` y `nombre`, pero **parsea defensivamente** por si las claves difieren
(ej. `id_categoria`, `descripcion`). Si la estructura real no calza, deja el parseo
aislado en el modelo para que sea fácil ajustarlo.

### Volley — organización

- Crea un **singleton `VolleySingleton`** con una única `RequestQueue`
  (`RequestQueue.getInstance(context)`), usando `getApplicationContext()`.
- Usa `JsonObjectRequest` (o `StringRequest` + parseo manual) con listeners de
  éxito y error. En error, muestra `Toast` con mensaje claro y loguea el detalle.
- Encapsula cada endpoint en su propio método (ej. `cargarCategorias(callback)`,
  `cargarSubcategorias(idCategoria, callback)`, `cargarLugares(lat, lng, radio,
  idCat, idSubcat, callback)`), devolviendo resultados por interfaz callback.

## Pantalla / Layout (una sola Activity con mapa)

Replica el layout de la maqueta y añade los spinners de filtro. De arriba hacia abajo:

1. **Encabezado** con el escudo de la UTEQ y el título "Mapa Lugares Turísticos
   Quevedo".
2. Fila de **filtros**:
   - `Spinner` **Categoría**
   - `Spinner` **Subcategoría** (deshabilitado hasta que se elija una categoría)
3. Fila con `TextView`/`EditText` de **Latitud** y **Longitud** (solo lectura o
   editables, como en la maqueta) y el **Slider de Radio**.
4. **`SupportMapFragment`** ocupando el resto de la pantalla.

Usa componentes Material (`com.google.android.material.slider.Slider`). El slider:

```xml
android:stepSize="1"  android:value="1"  android:valueFrom="0"  android:valueTo="5"
```

## Lógica de la Activity (`implements OnMapReadyCallback`)

**Estado inicial** (igual que la clase):
```java
lat = -1.02313;  lng = -79.459561;  radio = 1;
```

En `onMapReady`:
- Guarda `GoogleMap mMap`. Activa `getUiSettings().setZoomControlsEnabled(true)`.
- Mueve la cámara al punto inicial con `newLatLngZoom`.
- Registra listeners (abajo) y dispara la **primera carga**: primero categorías,
  luego lugares.

**Flujo de filtros:**
1. Al abrir, carga **categorías** con Volley y llénalas en el spinner (agrega una
   opción "Todas" al inicio).
2. Al seleccionar una **categoría**, carga sus **subcategorías** en el segundo
   spinner (con opción "Todas") y recarga los lugares del mapa.
3. Al seleccionar una **subcategoría**, recarga los lugares.
4. Cada recarga de lugares llama al listado principal. **Prioriza filtrado en
   servidor**: si el endpoint acepta `&categoria=` / `&subcategoria=`, añádelos
   cuando no sean "Todas". Si no los acepta, **filtra en el cliente** sobre el
   arreglo `data` usando los campos de categoría/subcategoría del lugar. Deja el
   filtrado en un método aparte para poder cambiar de estrategia fácil.

**Movimiento del mapa** (`setOnCameraIdleListener`): al quedar quieto, toma
`getCameraPosition().target`, actualiza `lat`/`lng`, refresca la interfaz
(`updateInterfaz()`) y vuelve a consultar lugares.

**Slider** (`addOnSliderTouchListener` / `addOnChangeListener`): al cambiar,
actualiza `radio`, refresca interfaz y recarga lugares.

**`updateInterfaz()`** (idéntico a la clase):
- Escribe `lat`/`lng` con formato `%.4f` en los TextView.
- Elimina el círculo anterior si existe y dibuja uno nuevo:
  ```java
  new CircleOptions()
     .center(new LatLng(lat, lng))
     .radius(radio * 100)                 // metros
     .strokeColor(Color.RED)
     .fillColor(Color.argb(50, 150, 50, 50));
  ```
- Ojo con el radio del query: la clase envía `radio/10.0` en la URL mientras dibuja
  `radio*100` metros. **Mantén exactamente ese comportamiento** salvo que se
  compruebe que la API espera otra escala.

**Marcadores:** antes de cada recarga, `for (Marker m : markers) m.remove();
markers.clear();`. Luego recórrelos desde el arreglo `data` y agrega un `Marker` por
lugar con `title = nombre` (y `snippet` con categoría/subcategoría si vienen).

**InfoWindow:** implementa `setOnMarkerClickListener` que haga
`marker.showInfoWindow(); return true;` para conservar el comportamiento del marcador.

## Arquitectura sugerida

- `model/`: `Categoria`, `Subcategoria`, `LugarTuristico` (POJOs con parseo desde
  `JSONObject`, defensivo con `optString`/`optDouble`).
- `network/`: `VolleySingleton`, `ApiService` (métodos por endpoint + interfaces
  callback), y una constante `BASE_URL`/endpoints en un `Constants`.
- `ui/`: la Activity del mapa y adapters de los spinners.
- Sin credenciales hardcodeadas fuera del `<<PLACEHOLDER>>` del Manifest.

## Entregables y criterios

- Proyecto que **compila y corre** en un emulador con Google Play.
- Al iniciar: mapa centrado en Quevedo, círculo de radio, categorías cargadas y
  marcadores visibles.
- Cambiar categoría → se cargan subcategorías y se refiltran marcadores.
- Mover el mapa o el slider → se actualizan lat/lng, círculo y marcadores.
- Manejo de errores de red con `Toast` y logs; nada de crashes por JSON nulo.
- Código en Java, comentado en español donde ayude, sin dependencias innecesarias.

## Antes de dar por terminado

1. Confírmame la **estructura real** de las respuestas de categorías y
   subcategorías (nombres exactos de claves) y ajusta los POJOs a ellas.
2. Verifica si el listado principal acepta filtro por categoría/subcategoría en la
   URL; indícame cuál de las dos estrategias de filtrado quedó activa.
3. Recuérdame registrar la **API key** y la huella SHA-1 en Google Cloud Console.
