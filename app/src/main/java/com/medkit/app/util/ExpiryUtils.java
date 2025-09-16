package com.medkit.app.util;

import com.medkit.app.data.db.entities.MedicineEntity;
import com.medkit.app.data.db.model.ExpiryStatus;
import com.medkit.app.R;

public class ExpiryUtils {

    public static class StatusColor {
        public final ExpiryStatus status;
        public final int colorRes;

        public StatusColor(ExpiryStatus s, int c) { status = s; colorRes = c; }
    }

    public static StatusColor resolveStatusColor(MedicineEntity e) {
        if (e.quantity <= 0) {
            return new StatusColor(ExpiryStatus.ZERO_STOCK, R.color.zero_gray);
        }
        Long exp = e.expiryAt;
        if (exp == null) {
            return new StatusColor(ExpiryStatus.OK, R.color.ok_green); // Нет даты — считаем "ОК", пользователь может добавить.
        }
        long now = System.currentTimeMillis();
        if (exp < now) {
            return new StatusColor(ExpiryStatus.EXPIRED, R.color.expired_red);
        }
        long threeMonths = 90L * 24L * 60L * 60L * 1000L;
        if (exp - now <= threeMonths) {
            return new StatusColor(ExpiryStatus.NEAR_EXPIRY, R.color.near_orange);
        }
        return new StatusColor(ExpiryStatus.OK, R.color.ok_green);
    }
}
