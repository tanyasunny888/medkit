package com.medkit.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.medkit.app.databinding.ActivityMainBinding;
import com.medkit.app.ui.add.AddMedicineActivity;
import com.medkit.app.ui.reports.ReportsActivity;
import com.medkit.app.ui.terms.TermsActivity;
import com.medkit.app.util.Prefs;
import com.medkit.app.workers.ExpiryCheckWorker;

import java.time.Duration;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding vb;
    private MedicineListViewModel vm;
    private MedicinesAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // ⚡️ обязательно первым

        // Проверка согласия с условиями
        if (!Prefs.isTermsAccepted(this)) {
            startActivity(new Intent(this, TermsActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        vb = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        // Запускаем воркер напоминаний
        scheduleDailyWorker();

        vm = new ViewModelProvider(this).get(MedicineListViewModel.class);

        adapter = new MedicinesAdapter(
                this,
                e -> vm.toggleAlwaysRequired(e),
                (e, newQty) -> vm.updateQuantity(e, newQty),
                e -> vm.togglePrescription(e),
                vm::resolveStatusColor
        );

        vb.list.setLayoutManager(new LinearLayoutManager(this));
        vb.list.setAdapter(adapter);

        vm.observeAll().observe(this, this::renderList);

        vb.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddMedicineActivity.class)));

        vb.fabMenu.setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class)));
    }

    private void renderList(List<?> items) {
        boolean empty = (items == null || items.isEmpty());
        vb.empty.setVisibility(empty ? View.VISIBLE : View.GONE);
        vb.list.setVisibility(empty ? View.GONE : View.VISIBLE);
        adapter.submit((List) items);
    }

    private void scheduleDailyWorker() {
        PeriodicWorkRequest req =
                new PeriodicWorkRequest.Builder(
                        ExpiryCheckWorker.class,
                        Duration.ofDays(1)
                ).build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "expiry_daily",
                ExistingPeriodicWorkPolicy.KEEP,
                req
        );
    }
}
