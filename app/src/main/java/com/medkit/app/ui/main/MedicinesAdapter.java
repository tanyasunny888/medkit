package com.medkit.app.ui.main;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medkit.app.R;
import com.medkit.app.data.db.entities.MedicineEntity;
import com.medkit.app.data.db.model.UnitType;
import com.medkit.app.util.ExpiryUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MedicinesAdapter extends RecyclerView.Adapter<MedicinesAdapter.VH> {

    public interface OnToggleAlways { void onToggle(MedicineEntity e); }
    public interface OnChangeQty { void onChange(MedicineEntity e, int newQty); }
    public interface OnToggleRx { void onToggle(MedicineEntity e); }
    public interface StatusResolver { ExpiryUtils.StatusColor resolve(MedicineEntity e); }

    private final Context ctx;
    private final OnToggleAlways onToggleAlways;
    private final OnChangeQty onChangeQty;
    private final OnToggleRx onToggleRx;
    private final StatusResolver resolver;

    private final SimpleDateFormat DMY = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    private final List<MedicineEntity> data = new ArrayList<>();

    public MedicinesAdapter(Context c, OnToggleAlways a, OnChangeQty q, OnToggleRx r, StatusResolver sr) {
        ctx = c; onToggleAlways = a; onChangeQty = q; onToggleRx = r; resolver = sr;
    }

    public void submit(List<MedicineEntity> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_medicine, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        MedicineEntity e = data.get(i);
        h.name.setText(e.name);

        String unit = UnitType.fromString(e.unit).name().toLowerCase(Locale.ROOT);
        String expiry = (e.expiryAt == null) ? "срок: —" : ("срок: " + DMY.format(e.expiryAt));
        String country = (e.manufacturerCountry == null) ? "" : ("• " + e.manufacturerCountry);
        h.sub.setText(expiry + "  •  " + unit + "  " + country);

        h.qty.setText(String.valueOf(e.quantity));
        h.qView.setOnClickListener(v -> askNewQty(e));

        h.always.setChecked(e.alwaysRequired);
        h.always.setOnCheckedChangeListener((buttonView, isChecked) -> onToggleAlways.onToggle(e));

        // RX знак
        if (e.prescription) {
            h.rx.setText("!");
            h.rx.setTextColor(ctx.getColor(R.color.expired_red));
        } else {
            h.rx.setText("✓");
            h.rx.setTextColor(ctx.getColor(R.color.ok_green));
        }
        h.rx.setOnClickListener(v -> onToggleRx.onToggle(e));

        // Цвет индикатора
        ExpiryUtils.StatusColor sc = resolver.resolve(e);
        h.statusDot.setBackgroundColor(ctx.getColor(sc.colorRes));
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        View statusDot;
        TextView name, sub, qty, rx;
        View qView;
        android.widget.CheckBox always;
        VH(@NonNull View v) {
            super(v);
            statusDot = v.findViewById(R.id.statusDot);
            name = v.findViewById(R.id.name);
            sub = v.findViewById(R.id.sub);
            qty = v.findViewById(R.id.qty);
            qView = qty;
            always = v.findViewById(R.id.always);
            rx = v.findViewById(R.id.rx);
        }
    }

    private void askNewQty(MedicineEntity e) {
        final EditText input = new EditText(ctx);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        input.setText(String.valueOf(e.quantity));
        new AlertDialog.Builder(ctx)
                .setTitle("Изменить количество")
                .setView(input)
                .setPositiveButton("OK", (d, w) -> {
                    try {
                        int newQty = Integer.parseInt(input.getText().toString().trim());
                        onChangeQty.onChange(e, newQty);
                    } catch (Exception ignored) {}
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}
