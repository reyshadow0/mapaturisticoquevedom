package com.example.mapaturisticoquevedo.network;

import com.example.mapaturisticoquevedo.model.LugarTuristico;

import java.util.ArrayList;
import java.util.List;

/**
 * Filtrado en cliente, usado solo si Constants.FILTRO_EN_SERVIDOR es false o si el
 * servidor ignora los parámetros de categoría/subcategoría.
 */
public class FiltroLugares {

    public static List<LugarTuristico> filtrar(List<LugarTuristico> lugares,
                                                 String idCategoria, String idSubcategoria) {
        if (idCategoria == null && idSubcategoria == null) {
            return lugares;
        }
        List<LugarTuristico> resultado = new ArrayList<>();
        for (LugarTuristico lugar : lugares) {
            boolean coincideCategoria = idCategoria == null
                    || idCategoria.equals(lugar.getCategoriaId());
            boolean coincideSubcategoria = idSubcategoria == null
                    || idSubcategoria.equals(lugar.getSubcategoriaId());
            if (coincideCategoria && coincideSubcategoria) {
                resultado.add(lugar);
            }
        }
        return resultado;
    }

    private FiltroLugares() {
    }
}
