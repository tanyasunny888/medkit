package com.medkit.app.data.db.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "medicines")
public class MedicineEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String name = "";                  // название (с дозировкой в строке)
    public String manufacturerCountry;                 // страна
    public int quantity;                               // количество
    @NonNull public String unit = "PIECES";            // UnitType as String
    public Long expiryAt;                              // millis UTC конца дня
    public boolean alwaysRequired;                     // “всегда должно быть”
    public boolean prescription;                       // рецептурный
    public String sourceUrl;                           // ссылка на источник показаний
    public String indication;                          // краткая справка/показания
    public String barcode;                             // EAN/UPC/QR
    public long addedAt;                               // millis
    public long updatedAt;                             // millis
}
