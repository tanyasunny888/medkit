package com.medkit.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import com.medkit.app.data.db.entities.MedicineEntity;

import java.util.List;

@Dao
public interface MedicineDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MedicineEntity e);

    @Update
    int update(MedicineEntity e);

    @Delete
    int delete(MedicineEntity e);

    @Query("SELECT * FROM medicines ORDER BY updatedAt DESC")
    LiveData<List<MedicineEntity>> observeAll();

    // Для отчёта закупок: всегда должно быть, но пусто или меньше/равно 0
    @Query("SELECT * FROM medicines WHERE alwaysRequired = 1 AND quantity <= 0 ORDER BY name ASC")
    LiveData<List<MedicineEntity>> observeToBuy();

    // Для отчёта по срокам (сначала просрочка, потом нули, потом близкие, затем ок):
    // Сортировку статуса (цветов) удобнее делать в коде, но базовую выборку дадим:
    @Query("SELECT * FROM medicines " +
            "ORDER BY CASE WHEN expiryAt IS NULL THEN 1 ELSE 0 END, " +
            "expiryAt ASC, quantity ASC, name ASC")
    LiveData<List<MedicineEntity>> observeForExpiryReport();


    // Примеры выборок под напоминания:
    @Query("SELECT * FROM medicines WHERE expiryAt IS NOT NULL AND expiryAt < :now")
    List<MedicineEntity> getExpired(long now);

    @Query("SELECT * FROM medicines WHERE expiryAt IS NOT NULL AND expiryAt BETWEEN :from AND :to")
    List<MedicineEntity> getExpiringBetween(long from, long to);

    @Query("SELECT * FROM medicines WHERE alwaysRequired = 1 AND quantity <= 0")
    List<MedicineEntity> getToBuyNow();
}
