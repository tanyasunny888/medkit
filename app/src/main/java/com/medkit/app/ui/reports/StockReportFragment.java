package com.medkit.app.ui.reports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.medkit.app.data.db.entities.MedicineEntity;
import com.medkit.app.databinding.FragmentStockReportBinding;
import com.medkit.app.ui.main.MedicinesAdapter;
import com.medkit.app.ui.main.MedicineListViewModel;
import com.medkit.app.util.ExpiryUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StockReportFragment extends Fragment {

    private FragmentStockReportBinding vb;
    private MedicinesAdapter adapter;
    private MedicineListViewModel vm;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        vb = FragmentStockReportBinding.inflate(inflater, container, false);

        vm = new ViewModelProvider(requireActivity()).get(MedicineListViewModel.class);

        adapter = new MedicinesAdapter(getContext(),
                e -> vm.toggleAlwaysRequired(e),
                (e, q) -> vm.updateQuantity(e, q),
                e -> vm.togglePrescription(e),
                vm::resolveStatusColor);

        vb.list.setLayoutManager(new LinearLayoutManager(getContext()));
        vb.list.setAdapter(adapter);

        vm.observeAll().observe(getViewLifecycleOwner(), this::renderSorted);
        return vb.getRoot();
    }

    private void renderSorted(List<MedicineEntity> items) {
        if (items == null) items = new ArrayList<>();
        List<MedicineEntity> list = new ArrayList<>(items);
        // Сортировка: EXPIRED, ZERO, NEAR, OK
        list.sort(Comparator.comparingInt(this::rankStatus).thenComparing(e -> e.name));
        adapter.submit(list);
    }

    private int rankStatus(MedicineEntity e) {
        ExpiryUtils.StatusColor sc = vm.resolveStatusColor(e);
        switch (sc.status) {
            case EXPIRED: return 0;
            case ZERO_STOCK: return 1;
            case NEAR_EXPIRY: return 2;
            default: return 3;
        }
    }
}
