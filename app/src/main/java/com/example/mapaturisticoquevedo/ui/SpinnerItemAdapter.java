package com.example.mapaturisticoquevedo.ui;

import android.content.Context;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;

import java.util.List;

/**
 * ArrayAdapter genérico para los spinners de categoría/subcategoría.
 * El texto mostrado depende del toString() de cada item (Categoria/Subcategoria).
 */
public class SpinnerItemAdapter<T> extends ArrayAdapter<T> {

    public SpinnerItemAdapter(@NonNull Context context, @NonNull List<T> items) {
        super(context, android.R.layout.simple_spinner_item, items);
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }
}
