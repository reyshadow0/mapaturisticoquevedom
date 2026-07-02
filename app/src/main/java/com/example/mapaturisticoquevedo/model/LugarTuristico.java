package com.example.mapaturisticoquevedo.model;

import org.json.JSONObject;

/**
 * Parseo defensivo del listado de lugares turísticos: solo lat/lng/nombre son
 * obligatorios; el resto se usa si viene presente en la respuesta.
 */
public class LugarTuristico {

    private final double lat;
    private final double lng;
    private final String nombre;
    private final String categoria;
    private final String subcategoria;
    private final String categoriaId;
    private final String subcategoriaId;
    private final String descripcion;
    private final String direccion;

    public LugarTuristico(double lat, double lng, String nombre, String categoria,
                           String subcategoria, String categoriaId, String subcategoriaId,
                           String descripcion, String direccion) {
        this.lat = lat;
        this.lng = lng;
        this.nombre = nombre;
        this.categoria = categoria;
        this.subcategoria = subcategoria;
        this.categoriaId = categoriaId;
        this.subcategoriaId = subcategoriaId;
        this.descripcion = descripcion;
        this.direccion = direccion;
    }

    public static LugarTuristico fromJson(JSONObject json) {
        // lat/lng llegan como String desde el API; optDouble los convierte igual.
        double lat = json.optDouble("lat", 0);
        double lng = json.optDouble("lng", 0);
        String nombre = json.optString("nombre", "");
        String categoria = json.optString("categoria", "");
        String subcategoria = json.optString("subcategoria", "");
        String categoriaId = json.optString("categoria_id", "");
        String subcategoriaId = json.optString("subcategoria_id", "");
        String descripcion = json.optString("descripcion", "");
        String direccion = json.optString("direccion", "");
        return new LugarTuristico(lat, lng, nombre, categoria, subcategoria,
                categoriaId, subcategoriaId, descripcion, direccion);
    }

    public double getLat() {
        return lat;
    }

    public double getLng() {
        return lng;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getSubcategoria() {
        return subcategoria;
    }

    public String getCategoriaId() {
        return categoriaId;
    }

    public String getSubcategoriaId() {
        return subcategoriaId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getDireccion() {
        return direccion;
    }

    /** Snippet del InfoWindow con la info disponible. */
    public String buildSnippet() {
        StringBuilder sb = new StringBuilder();
        if (!categoria.isEmpty()) sb.append(categoria);
        if (!subcategoria.isEmpty()) sb.append(sb.length() > 0 ? " / " : "").append(subcategoria);
        if (!direccion.isEmpty()) sb.append(sb.length() > 0 ? "\n" : "").append(direccion);
        if (!descripcion.isEmpty()) sb.append(sb.length() > 0 ? "\n" : "").append(descripcion);
        return sb.toString();
    }
}
