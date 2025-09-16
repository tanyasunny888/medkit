package com.medkit.app.data.db.model;

public enum ExpiryStatus {
    EXPIRED,       // просрочено
    NEAR_EXPIRY,   // 0..90 дней
    OK,            // срок дальше 90 дней
    ZERO_STOCK     // количество <= 0
}
