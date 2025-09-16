# 💊 MedKit – приложение для учёта домашней аптечки

![MedKit Banner](docs/banner.png) 

---

## 📌 Описание
MedKit — это Android-приложение (Java, Android Studio), которое помогает вести учёт лекарств и расходников в домашней аптечке:

- 📋 Список препаратов с количеством и сроком годности
- 🔍 Ввод вручную, через фото или сканирование штрих-кода/QR
- 🔔 Напоминания о скором окончании срока (WorkManager)
- 🛒 Отчёт о том, что нужно докупить
- 💊 Справка по показаниям + ссылка на источник
- ✅ Пометка «рецептурный» или «без рецепта»
- 🎨 Дизайн в стиле *glass* (мятно-голубо-зелёный интерфейс)

⚠️ **Важно:** приложение не является медицинским изделием. Перед использованием пользователь должен принять условия.

---

## 🚀 Функциональность

- **Главный экран**: «В вашей аптечке»
- **Добавление препарата**:  
  ➕ вручную, 📸 фото, 📦 сканирование штрих-кода
- **Учёт**: количество (таблетки, штуки, тюбики и т.д.), срок годности
- **Отчёты**:
    - по запасам (с цветовой индикацией: красный — просрочено, оранжевый — скоро истекает, серый — закончилось, зелёный — в норме)
    - на закупку (всё, что отмечено «должно быть всегда»)
- **Уведомления**: ежедневная проверка сроков годности (WorkManager)

---

## 🛠️ Технологии

- ☕ **Java 17**
- 🏗️ **MVVM** (ViewModel + LiveData + Repository + Room)
- 🗄️ **Room** (SQLite)
- ⏰ **WorkManager** (ежедневные задачи)
- 📷 **ZXing** (сканирование штрих-кодов)
- 🔠 **ML Kit** (OCR по фото)
- 🎨 **Material Design 3** (UI, glass-стиль)

---

## 📂 Архитектура проекта
app/
└─ src/main/java/com/medkit/app/
├─ data/ # Room (Entity, Dao, Repository, Database)
├─ ui/
│ ├─ main/ # MainActivity, список
│ ├─ add/ # AddMedicineActivity
│ ├─ reports/ # ReportsActivity + фрагменты
│ ├─ scan/ # BarcodeScanActivity, PhotoOcrActivity
│ └─ terms/ # TermsActivity (условия использования)
├─ util/ # Prefs, ExpiryUtils
└─ workers/ # ExpiryCheckWorker


---

## ⚡ Запуск

1. Склонировать проект:
   ```bash
   git clone https://github.com/username/medkit.git

Открыть в Android Studio

Проверить зависимости в build.gradle:

implementation "androidx.room:room-runtime:2.6.1"
annotationProcessor "androidx.room:room-compiler:2.6.1"

implementation "androidx.lifecycle:lifecycle-viewmodel:2.8.4"
implementation "androidx.lifecycle:lifecycle-livedata:2.8.4"

implementation "androidx.work:work-runtime:2.9.0"

implementation "com.journeyapps:zxing-android-embedded:4.3.0"
implementation "com.google.mlkit:text-recognition:16.0.0"
implementation "com.google.android.material:material:1.12.0"


Собрать и запустить (minSdk 24, targetSdk 34).

📸 Скриншоты
Экран условий	Главный экран	Добавление	Отчёт



⚠️ Дисклеймер

Приложение носит исключительно справочный характер и не заменяет консультацию врача.
Разработчики не несут ответственности за самостоятельное использование информации.

📄 Лицензия
MIT License
