package com.example.mapaturisticoquevedo.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapaturisticoquevedo.R;
import com.example.mapaturisticoquevedo.model.Categoria;
import com.example.mapaturisticoquevedo.model.LugarTuristico;
import com.example.mapaturisticoquevedo.model.Subcategoria;
import com.example.mapaturisticoquevedo.network.ApiService;
import com.example.mapaturisticoquevedo.network.Constants;
import com.example.mapaturisticoquevedo.network.FiltroLugares;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapaTuristicoActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapaTuristicoActivity";

    private double lat = -1.02313;
    private double lng = -79.459561;
    private float radio = 1;

    private GoogleMap mMap;
    private Circle circuloRadio;
    private final List<Marker> markers = new ArrayList<>();
    private final ApiService apiService = new ApiService();

    private Spinner spinnerCategoria;
    private Spinner spinnerSubcategoria;
    private TextView tvLat;
    private TextView tvLng;
    private Slider sliderRadio;

    private List<Categoria> categorias = new ArrayList<>();
    private List<Subcategoria> subcategorias = new ArrayList<>();

    // null = opción "Todas"
    private String categoriaSeleccionadaId = null;
    private String subcategoriaSeleccionadaId = null;

    private boolean ignorarSeleccionCategoria = false;
    private boolean ignorarSeleccionSubcategoria = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLat = findViewById(R.id.tvLat);
        tvLng = findViewById(R.id.tvLng);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        spinnerSubcategoria = findViewById(R.id.spinnerSubcategoria);
        sliderRadio = findViewById(R.id.sliderRadio);

        configurarSpinners();
        configurarSlider();

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void configurarSpinners() {
        spinnerCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                if (ignorarSeleccionCategoria) {
                    ignorarSeleccionCategoria = false;
                    return;
                }
                Categoria seleccionada = categorias.get(position);
                categoriaSeleccionadaId = seleccionada.getId();

                if (categoriaSeleccionadaId == null) {
                    subcategorias = new ArrayList<>();
                    subcategoriaSeleccionadaId = null;
                    spinnerSubcategoria.setAdapter(null);
                    spinnerSubcategoria.setEnabled(false);
                    recargarLugares();
                } else {
                    cargarSubcategorias(categoriaSeleccionadaId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // no-op
            }
        });

        spinnerSubcategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                if (ignorarSeleccionSubcategoria) {
                    ignorarSeleccionSubcategoria = false;
                    return;
                }
                Subcategoria seleccionada = subcategorias.get(position);
                subcategoriaSeleccionadaId = seleccionada.getId();
                recargarLugares();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // no-op
            }
        });
    }

    private void configurarSlider() {
        sliderRadio.addOnChangeListener((slider, value, fromUser) -> {
            radio = value;
            updateInterfaz();
        });
        sliderRadio.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {
                // no-op
            }

            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                recargarLugares();
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(lat, lng), 15f));
        updateInterfaz();

        mMap.setOnCameraIdleListener(() -> {
            LatLng target = mMap.getCameraPosition().target;
            lat = target.latitude;
            lng = target.longitude;
            updateInterfaz();
            recargarLugares();
        });

        mMap.setOnMarkerClickListener(marker -> {
            marker.showInfoWindow();
            return true;
        });

        cargarCategorias();
    }

    private void cargarCategorias() {
        apiService.cargarCategorias(this, new ApiService.CategoriasCallback() {
            @Override
            public void onSuccess(List<Categoria> lista) {
                categorias = new ArrayList<>();
                categorias.add(new Categoria(null, getString(R.string.opcion_todas)));
                categorias.addAll(lista);

                ignorarSeleccionCategoria = true;
                spinnerCategoria.setAdapter(new SpinnerItemAdapter<>(MapaTuristicoActivity.this, categorias));

                recargarLugares();
            }

            @Override
            public void onError(String mensaje) {
                Toast.makeText(MapaTuristicoActivity.this,
                        getString(R.string.error_categorias, mensaje), Toast.LENGTH_LONG).show();
                Log.e(TAG, "cargarCategorias: " + mensaje);
                recargarLugares();
            }
        });
    }

    private void cargarSubcategorias(String idCategoria) {
        apiService.cargarSubcategorias(this, idCategoria, new ApiService.SubcategoriasCallback() {
            @Override
            public void onSuccess(List<Subcategoria> lista) {
                subcategorias = new ArrayList<>();
                subcategorias.add(new Subcategoria(null, getString(R.string.opcion_todas)));
                subcategorias.addAll(lista);
                subcategoriaSeleccionadaId = null;

                ignorarSeleccionSubcategoria = true;
                spinnerSubcategoria.setAdapter(new SpinnerItemAdapter<>(MapaTuristicoActivity.this, subcategorias));
                spinnerSubcategoria.setEnabled(true);

                recargarLugares();
            }

            @Override
            public void onError(String mensaje) {
                Toast.makeText(MapaTuristicoActivity.this,
                        getString(R.string.error_subcategorias, mensaje), Toast.LENGTH_LONG).show();
                Log.e(TAG, "cargarSubcategorias: " + mensaje);
                spinnerSubcategoria.setEnabled(false);
                recargarLugares();
            }
        });
    }

    private void recargarLugares() {
        apiService.cargarLugares(this, lat, lng, radio, categoriaSeleccionadaId, subcategoriaSeleccionadaId,
                new ApiService.LugaresCallback() {
                    @Override
                    public void onSuccess(List<LugarTuristico> lugares) {
                        List<LugarTuristico> resultado = lugares;
                        if (!Constants.FILTRO_EN_SERVIDOR) {
                            resultado = FiltroLugares.filtrar(lugares, categoriaSeleccionadaId, subcategoriaSeleccionadaId);
                        }
                        pintarMarcadores(resultado);
                    }

                    @Override
                    public void onError(String mensaje) {
                        Toast.makeText(MapaTuristicoActivity.this,
                                getString(R.string.error_lugares, mensaje), Toast.LENGTH_LONG).show();
                        Log.e(TAG, "cargarLugares: " + mensaje);
                    }
                });
    }

    private void pintarMarcadores(List<LugarTuristico> lugares) {
        for (Marker marker : markers) {
            marker.remove();
        }
        markers.clear();

        if (mMap == null) return;

        for (LugarTuristico lugar : lugares) {
            MarkerOptions options = new MarkerOptions()
                    .position(new LatLng(lugar.getLat(), lugar.getLng()))
                    .title(lugar.getNombre())
                    .snippet(lugar.buildSnippet());
            Marker marker = mMap.addMarker(options);
            if (marker != null) {
                markers.add(marker);
            }
        }
    }

    private void updateInterfaz() {
        tvLat.setText(getString(R.string.etiqueta_lat, String.format(Locale.US, "%.4f", lat)));
        tvLng.setText(getString(R.string.etiqueta_lng, String.format(Locale.US, "%.4f", lng)));

        if (mMap == null) return;

        if (circuloRadio != null) {
            circuloRadio.remove();
        }
        circuloRadio = mMap.addCircle(new CircleOptions()
                .center(new LatLng(lat, lng))
                .radius(radio * 100)
                .strokeColor(Color.RED)
                .fillColor(Color.argb(50, 150, 50, 50)));
    }
}
