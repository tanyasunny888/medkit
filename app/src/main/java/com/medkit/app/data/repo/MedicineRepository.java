package com.medkit.app.data.repo;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.medkit.app.data.db.AppDatabase;
import com.medkit.app.data.db.MedicineDao;
import com.medkit.app.data.db.entities.MedicineEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MedicineRepository {

    private final MedicineDao dao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private static volatile MedicineRepository INSTANCE;

    private MedicineRepository(Context ctx) {
        dao = AppDatabase.get(ctx).medicineDao();
    }

    public static MedicineRepository get(Context ctx) {
        if (INSTANCE == null) {
            synchronized (MedicineRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new MedicineRepository(ctx.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    public LiveData<List<MedicineEntity>> observeAll() {
        return dao.observeAll();
    }

    public LiveData<List<MedicineEntity>> observeToBuy() {
        return dao.observeToBuy();
    }

    public LiveData<List<MedicineEntity>> observeForExpiryReport() {
        return dao.observeForExpiryReport();
    }

    public void insertAsync(MedicineEntity e) {
        long now = System.currentTimeMillis();
        e.addedAt = (e.addedAt == 0 ? now : e.addedAt);
        e.updatedAt = now;
        io.execute(() -> dao.insert(e));
    }

    public void updateAsync(MedicineEntity e) {
        e.updatedAt = System.currentTimeMillis();
        io.execute(() -> dao.update(e));
    }

    public void deleteAsync(MedicineEntity e) {
        io.execute(() -> dao.delete(e));
    }

    // Синхронные вспомогательные (для WorkManager)
    public List<MedicineEntity> getExpired(long now) { return dao.getExpired(now); }

    public List<MedicineEntity> getExpiringBetween(long from, long to) {
        return dao.getExpiringBetween(from, to);
    }

    public List<MedicineEntity> getToBuyNow() { return dao.getToBuyNow(); }
}

