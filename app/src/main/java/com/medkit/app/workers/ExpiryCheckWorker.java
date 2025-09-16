package com.medkit.app.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.medkit.app.R;
import com.medkit.app.data.db.entities.MedicineEntity;
import com.medkit.app.data.repo.MedicineRepository;

import java.util.Calendar;
import java.util.List;

public class ExpiryCheckWorker extends Worker {

    public static final String CHANNEL_ID = "expiry_channel";

    public ExpiryCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        MedicineRepository repo = MedicineRepository.get(ctx);

        long now = System.currentTimeMillis();
        Calendar calTo = Calendar.getInstance();
        calTo.add(Calendar.DAY_OF_YEAR, 90);
        long to = calTo.getTimeInMillis();

        List<MedicineEntity> expired = repo.getExpired(now);
        List<MedicineEntity> expiring = repo.getExpiringBetween(now, to);
        List<MedicineEntity> toBuy = repo.getToBuyNow();

        int count = expired.size() + expiring.size() + toBuy.size();
        if (count > 0) {
            String text = "Просрочено: " + expired.size() + ", скоро истекут: " + expiring.size() + ", к закупке: " + toBuy.size();
            notify(ctx, text);
        }
        return Result.success();
    }

    private void notify(Context ctx, String text) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel ch = new android.app.NotificationChannel(
                    CHANNEL_ID, "Сроки/закупка", android.app.NotificationManager.IMPORTANCE_DEFAULT);
            ((android.app.NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Аптечка: внимание")
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat.from(ctx).notify(1001, b.build());
    }
}
