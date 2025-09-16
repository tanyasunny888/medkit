package com.medkit.app.ui.add;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputFilter;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.medkit.app.R;
import com.medkit.app.data.db.entities.MedicineEntity;
import com.medkit.app.data.db.model.UnitType;
import com.medkit.app.data.repo.MedicineRepository;
import com.medkit.app.databinding.ActivityAddMedicineBinding;
import com.medkit.app.util.DateUtils;
import com.medkit.app.util.OcrParser;

import java.io.IOException;
import java.util.Calendar;
import java.util.Locale;

public class AddMedicineActivity extends AppCompatActivity {

    private ActivityAddMedicineBinding vb;
    private final Calendar expiryCal = Calendar.getInstance();
    private Long expiryMillis = null;

    private final ActivityResultLauncher<String> cameraPerm =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) startBarcodeScan();
                else Toast.makeText(this, "Нет разрешения на камеру", Toast.LENGTH_SHORT).show();
            });

    private final ActivityResultLauncher<Intent> takePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), res -> {
                if (res.getResultCode() == RESULT_OK && res.getData() != null) {
                    Bitmap bmp = (Bitmap) res.getData().getExtras().get("data");
                    handleOcr(bmp);
                }
            });

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        Bitmap bmp = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                        handleOcr(bmp);
                    } catch (IOException e) {
                        Toast.makeText(this, "Ошибка чтения изображения", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityAddMedicineBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        // Единицы измерения
        vb.unit.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"таблетки (PILLS)", "тюбики (TUBES)", "штуки (PIECES)"}
        ));

        // Ввод срока — DatePicker + подтверждение
        vb.expiry.setOnClickListener(v -> showDatePicker());
        vb.expiry.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) confirmExpiryFromText();
        });

        // Скан штрих-кода
        vb.btnScanBarcode.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                cameraPerm.launch(Manifest.permission.CAMERA);
            } else startBarcodeScan();
        });

        // Фото (камера) для OCR
        vb.btnTakePhoto.setOnClickListener(v -> {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            takePhotoLauncher.launch(i);
        });

        // Фото из галереи для OCR
        vb.btnPickFromGallery.setOnClickListener(v -> galleryLauncher.launch("image/*"));

        // Сохранить
        vb.btnSave.setOnClickListener(v -> save());
        vb.btnCancel.setOnClickListener(v -> finish());

        // Лёгкий ввод: ограничения
        vb.name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(100)});
        vb.indication.setFilters(new InputFilter[]{new InputFilter.LengthFilter(500)});
        vb.sourceUrl.setFilters(new InputFilter[]{new InputFilter.LengthFilter(300)});
    }

    private void startBarcodeScan() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class);
        integrator.setOrientationLocked(false);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
        integrator.setPrompt("Наведите камеру на штрих-код/QR");
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                vb.barcode.setText(result.getContents());
                Toast.makeText(this, "Штрих-код: " + result.getContents(), Toast.LENGTH_SHORT).show();
                // Тут можно вызвать сетевой поиск показаний/ссылки по штрих-коду (в будущем).
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void showDatePicker() {
        final Calendar c = (expiryMillis != null) ? (Calendar) expiryCal.clone() : Calendar.getInstance();
        DatePickerDialog dp = new DatePickerDialog(
                this,
                (DatePicker view, int y, int m, int d) -> {
                    expiryCal.set(y, m, d, 23, 59, 59);
                    expiryMillis = expiryCal.getTimeInMillis();
                    confirmExpiryDialog();
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        );
        dp.show();
    }

    private void confirmExpiryFromText() {
        String raw = vb.expiry.getText().toString().trim();
        if (TextUtils.isEmpty(raw)) { expiryMillis = null; return; }
        Long parsed = DateUtils.parseExpiryOrNull(raw);
        if (parsed != null) {
            expiryMillis = DateUtils.endOfDay(parsed);
            confirmExpiryDialog();
        } else {
            Toast.makeText(this, "Не удалось распознать дату. Укажите DD.MM.YYYY", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmExpiryDialog() {
        String dmy = new java.text.SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(expiryMillis);
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Подтвердите срок годности")
                .setMessage("Срок годности " + dmy + " верно?")
                .setPositiveButton("Верно", (d,w) -> vb.expiry.setText(dmy))
                .setNegativeButton("Изменить", (d,w) -> { /* оставить поле редактируемым */ })
                .show();
    }

    private void handleOcr(Bitmap bmp) {
        vb.progress.setVisibility(View.VISIBLE);
        OcrParser.extractAsync(bmp, (nameCandidate, dateCandidate) -> {
            vb.progress.setVisibility(View.GONE);
            if (!TextUtils.isEmpty(nameCandidate) && TextUtils.isEmpty(vb.name.getText())) {
                vb.name.setText(nameCandidate);
            }
            if (!TextUtils.isEmpty(dateCandidate)) {
                vb.expiry.setText(dateCandidate);
                confirmExpiryFromText();
            } else {
                Toast.makeText(this, "Дата не найдена. Укажите вручную", Toast.LENGTH_SHORT).show();
            }
        }, e -> {
            vb.progress.setVisibility(View.GONE);
            Toast.makeText(this, "Ошибка OCR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void save() {
        String name = vb.name.getText().toString().trim();
        if (TextUtils.isEmpty(name)) { vb.name.setError("Укажите название"); return; }

        int qty = 0;
        try { qty = Integer.parseInt(vb.quantity.getText().toString().trim()); } catch (Exception ignored) {}

        UnitType ut = UnitType.PIECES;
        int pos = vb.unit.getSelectedItemPosition();
        if (pos == 0) ut = UnitType.PILLS; else if (pos == 1) ut = UnitType.TUBES; else ut = UnitType.PIECES;

        MedicineEntity e = new MedicineEntity();
        e.name = name;
        e.quantity = qty;
        e.unit = ut.name();
        e.manufacturerCountry = vb.country.getText().toString().trim();
        e.expiryAt = expiryMillis;
        e.alwaysRequired = vb.alwaysRequired.isChecked();
        e.prescription = vb.prescription.isChecked();
        e.indication = vb.indication.getText().toString().trim();
        e.sourceUrl = vb.sourceUrl.getText().toString().trim();
        e.barcode = vb.barcode.getText().toString().trim();

        MedicineRepository.get(this).insertAsync(e);
        Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
        finish();
    }
}
