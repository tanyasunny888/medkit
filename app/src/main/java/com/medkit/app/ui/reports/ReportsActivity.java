package com.medkit.app.ui.reports;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.medkit.app.data.db.entities.MedicineEntity;
import com.medkit.app.databinding.ActivityReportsBinding;
import com.medkit.app.ui.main.MedicinesAdapter;
import com.medkit.app.ui.main.MedicineListViewModel;
import com.medkit.app.util.ExpiryUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReportsActivity extends AppCompatActivity {

    private ActivityReportsBinding vb;
    private MedicineListViewModel vm;
    private MedicinesAdapter adapter;
    private boolean toBuyMode = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityReportsBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        vm = new ViewModelProvider(this).get(MedicineListViewModel.class);

        adapter = new MedicinesAdapter(
                this,
                e -> vm.toggleAlwaysRequired(e),
                (e, q) -> vm.updateQuantity(e, q),
                e -> vm.togglePrescription(e),
                vm::resolveStatusColor
        );
        vb.list.setLayoutManager(new LinearLayoutManager(this));
        vb.list.setAdapter(adapter);

        vb.tabStocks.setOnClickListener(v -> switchMode(false));
        vb.tabToBuy.setOnClickListener(v -> switchMode(true));

        switchMode(false);
    }

    private void switchMode(boolean toBuy) {
        toBuyMode = toBuy;
        vb.tabStocks.setSelected(!toBuy);
        vb.tabToBuy.setSelected(toBuy);

        if (toBuyMode) {
            setTitle("Отчёт: к закупке");
            vm.observeAll().removeObservers(this);
            vm.observeToBuy().observe(this, list -> render(list, true));
        } else {
            setTitle("Отчёт: запасы");
            vm.observeToBuy().removeObservers(this);
            vm.observeForExpiryReport().observe(this, list -> render(sortByStatus(list), false));
        }
    }

    private List<MedicineEntity> sortByStatus(List<MedicineEntity> list) {
        if (list == null) return new ArrayList<>();
        // Сверху: просрочка (красн), затем нули (серый), далее близкие (оранж), потом ок (зелёный)
        return list.stream().sorted(Comparator.comparingInt(this::statusRank)).toList();
    }

    private int statusRank(MedicineEntity e) {
        ExpiryUtils.StatusColor sc = vm.resolveStatusColor(e);
        switch (sc.status) {
            case EXPIRED: return 0;
            case ZERO_STOCK: return 1;
            case NEAR_EXPIRY: return 2;
            default: return 3;
        }
    }

    private void render(List<MedicineEntity> items, boolean toBuyList) {
        boolean empty = (items == null || items.isEmpty());
        vb.empty.setVisibility(empty ? View.VISIBLE : View.GONE);
        vb.list.setVisibility(empty ? View.GONE : View.VISIBLE);
        adapter.submit(items);
    }
}
