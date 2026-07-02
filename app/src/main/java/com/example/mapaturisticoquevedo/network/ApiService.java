package com.example.mapaturisticoquevedo.network;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.mapaturisticoquevedo.model.Categoria;
import com.example.mapaturisticoquevedo.model.LugarTuristico;
import com.example.mapaturisticoquevedo.model.Subcategoria;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Encapsula el consumo de las tres APIs del web service, siempre con Volley.
 * Cada método arma la URL, dispara el request y entrega el resultado ya
 * parseado por interfaz de callback.
 */
public class ApiService {

    private static final String TAG = "ApiService";

    public interface CategoriasCallback {
        void onSuccess(List<Categoria> categorias);

        void onError(String mensaje);
    }

    public interface SubcategoriasCallback {
        void onSuccess(List<Subcategoria> subcategorias);

        void onError(String mensaje);
    }

    public interface LugaresCallback {
        void onSuccess(List<LugarTuristico> lugares);

        void onError(String mensaje);
    }

    public void cargarCategorias(Context context, CategoriasCallback callback) {
        JsonArrayRequest request = new JsonArrayRequest(
                com.android.volley.Request.Method.GET,
                Constants.URL_CATEGORIAS,
                null,
                response -> callback.onSuccess(parseCategorias(response)),
                error -> {
                    String mensaje = describirError(error);
                    Log.e(TAG, "Error cargando categorías: " + mensaje);
                    callback.onError(mensaje);
                });
        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    public void cargarSubcategorias(Context context, String idCategoria, SubcategoriasCallback callback) {
        String url = Constants.URL_SUBCATEGORIAS + "/" + Uri.encode(idCategoria);
        JsonArrayRequest request = new JsonArrayRequest(
                com.android.volley.Request.Method.GET,
                url,
                null,
                response -> callback.onSuccess(parseSubcategorias(response)),
                error -> {
                    String mensaje = describirError(error);
                    Log.e(TAG, "Error cargando subcategorías: " + mensaje);
                    callback.onError(mensaje);
                });
        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    public void cargarLugares(Context context, double lat, double lng, float radio,
                               String idCategoria, String idSubcategoria, LugaresCallback callback) {
        Uri.Builder builder = Uri.parse(Constants.URL_LUGARES).buildUpon()
                .appendQueryParameter("lat", String.format(Locale.US, "%.6f", lat))
                .appendQueryParameter("lng", String.format(Locale.US, "%.6f", lng))
                .appendQueryParameter("radio", String.format(Locale.US, "%.2f", radio / 10.0));

        if (Constants.FILTRO_EN_SERVIDOR) {
            if (idCategoria != null) {
                builder.appendQueryParameter("categoria", idCategoria);
            }
            if (idSubcategoria != null) {
                builder.appendQueryParameter("subcategoria", idSubcategoria);
            }
        }

        JsonObjectRequest request = new JsonObjectRequest(
                com.android.volley.Request.Method.GET,
                builder.build().toString(),
                null,
                response -> callback.onSuccess(parseLugares(response)),
                error -> {
                    String mensaje = describirError(error);
                    Log.e(TAG, "Error cargando lugares: " + mensaje);
                    callback.onError(mensaje);
                });
        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    private List<Categoria> parseCategorias(JSONArray response) {
        List<Categoria> lista = new ArrayList<>();
        if (response == null) return lista;
        for (int i = 0; i < response.length(); i++) {
            JSONObject item = response.optJSONObject(i);
            if (item != null) lista.add(Categoria.fromJson(item));
        }
        return lista;
    }

    private List<Subcategoria> parseSubcategorias(JSONArray response) {
        List<Subcategoria> lista = new ArrayList<>();
        if (response == null) return lista;
        for (int i = 0; i < response.length(); i++) {
            JSONObject item = response.optJSONObject(i);
            if (item != null) lista.add(Subcategoria.fromJson(item));
        }
        return lista;
    }

    private List<LugarTuristico> parseLugares(JSONObject response) {
        List<LugarTuristico> lista = new ArrayList<>();
        JSONArray data = response != null ? response.optJSONArray("data") : null;
        if (data == null) return lista;
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i);
            if (item != null) lista.add(LugarTuristico.fromJson(item));
        }
        return lista;
    }

    private String describirError(VolleyError error) {
        if (error == null) return "desconocido";
        if (error.networkResponse != null) {
            return "HTTP " + error.networkResponse.statusCode;
        }
        return error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
    }
}
