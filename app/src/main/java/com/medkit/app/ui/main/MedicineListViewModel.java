package com.medkit.app.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.medkit.app.data.db.entities.MedicineEntity;
import com.medkit.app.data.repo.MedicineRepository;
import com.medkit.app.util.ExpiryUtils;

import java.util.List;

public class MedicineListViewModel extends AndroidViewModel {

    private final MedicineRepository repo;

    public MedicineListViewModel(@NonNull Application application) {
        super(application);
        repo = MedicineRepository.get(application);
    }

    public LiveData<List<MedicineEntity>> observeAll() {
        return repo.observeAll();
    }

    public LiveData<List<MedicineEntity>> observeToBuy() {
        return repo.observeToBuy();
    }

    public LiveData<List<MedicineEntity>> observeForExpiryReport() {
        return repo.observeForExpiryReport();
    }

    public void updateQuantity(MedicineEntity e, int newQty) {
        e.quantity = newQty;
        repo.updateAsync(e);
    }

    public void toggleAlwaysRequired(MedicineEntity e) {
        e.alwaysRequired = !e.alwaysRequired;
        repo.updateAsync(e);
    }

    public void togglePrescription(MedicineEntity e) {
        e.prescription = !e.prescription;
        repo.updateAsync(e);
    }

    public ExpiryUtils.StatusColor resolveStatusColor(MedicineEntity e) {
        return ExpiryUtils.resolveStatusColor(e);
    }
}

