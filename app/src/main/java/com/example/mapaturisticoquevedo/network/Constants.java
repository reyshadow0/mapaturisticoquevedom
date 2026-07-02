package com.example.mapaturisticoquevedo.network;

public class Constants {

    private static final String BASE_URL = "";

    public static final String URL_LUGARES = BASE_URL + "/lugar_turistico/json_getlistadoMapa";

    public static final String URL_CATEGORIAS = BASE_URL + "/categoria/getlistadoCB";

    // Se le concatena "/{idCategoria}" (parámetro de ruta, no query string).
    public static final String URL_SUBCATEGORIAS = BASE_URL + "/subcategoria/getlistadoCB";

    /**
     * Confirmado por prueba manual: json_getlistadoMapa devuelve exactamente el mismo
     * resultado con o sin &categoria=, es decir, IGNORA el filtro en servidor.
     * Por eso el filtrado se hace en cliente con FiltroLugares.
     */
    public static final boolean FILTRO_EN_SERVIDOR = false;

    private Constants() {
    }
}
