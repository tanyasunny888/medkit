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

import java.util.List;
import java.util.stream.Collectors;

public class ToBuyReportFragment extends Fragment {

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

        vm.observeAll().observe(getViewLifecycleOwner(), this::render);
        return vb.getRoot();
    }

    private void render(List<MedicineEntity> items) {
        if (items == null) { adapter.submit(null); return; }
        List<MedicineEntity> need = items.stream()
                .filter(e -> e.alwaysRequired && e.quantity <= 0)
                .sorted((a,b) -> a.name.compareToIgnoreCase(b.name))
                .collect(Collectors.toList());
        adapter.submit(need);
    }
}
