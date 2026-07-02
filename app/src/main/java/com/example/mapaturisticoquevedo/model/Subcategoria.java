package com.example.mapaturisticoquevedo.model;

import org.json.JSONObject;

/**
 * Parseo defensivo: acepta tanto {"id","nombre"} como {"id_subcategoria","descripcion"}.
 */
public class Subcategoria {

    private final String id;
    private final String nombre;

    public Subcategoria(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public static Subcategoria fromJson(JSONObject json) {
        String id = json.has("id") ? json.optString("id") : json.optString("id_subcategoria");
        String nombre = json.has("nombre") ? json.optString("nombre") : json.optString("descripcion");
        return new Subcategoria(id, nombre);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
