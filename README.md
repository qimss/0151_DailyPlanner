# DailyPlanner (Mobile)

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan aplikasi mobile **DailyPlanner** yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 (26 November 2026 - 30 November 2026)**

* **Inisialisasi & Setup Proyek** (`693e2b0`): Initial commit struktur awal proyek Android Jetpack Compose (`DailyPlanner`).
* **Konfigurasi Dependencies & Izin Jaringan** (`1189a1d`): Penambahan dependencies navigasi (`navigation-compose`), jaringan (`retrofit`, `okhttp`), penyimpanan token terenkripsi (`security-crypto`), pemuatan gambar (`coil-compose`), ikon Material, serta konfigurasi izin akses Internet pada `AndroidManifest.xml`.

📅 **Minggu 2 (3 Desember 2026)**

* **Dokumentasi Awal Repositori** (`59a296c`): Pembuatan berkas `README.md` pada repositori GitHub.

📅 **Minggu 3 (16 Desember 2026)**

* **Konfigurasi Jaringan, Aset & Komponen UI** (`13ba714`, `ca5eda7`, `e0189e9`): Pengaturan `usesCleartextTraffic` di `AndroidManifest.xml`, migrasi ke `kotlinx.serialization`, penambahan dependensi biometrik, aset logo `ic_logo_dailyplanner`, animasi `AnimatedTimeLogo`, font `Plus Jakarta Sans`, model `ApiResponse`, dan komponen `TimePickerField`.
* **Layer Data, Autentikasi & Keamanan Lokal** (`b79c0ea`): Implementasi `AuthApiService`, konfigurasi `RetrofitClient` (interceptor & silent refresh), `AuthModels`, `AuthRepository`, `AuthViewModel`, penyimpanan JWT terenkripsi (`TokenManager`), dan `BiometricHelper`.
* **Antarmuka Autentikasi, Profil & Navigasi** (`c2683e2`): Pembuatan `NavHostController` dan `Routes`, Bottom Navigation Bar, layar `LoginScreen`, `RegisterScreen`, `ProfileScreen`, `BiometricLock`, serta komponen reusable `ConfirmDialog` & `PasswordConfirmDialog`.

📅 **Minggu 4 (21 Desember 2026 - 23 Desember 2026)**

* **Struktur Awal Fitur Rutinitas & Pembersihan Aset** (`42ba882`, `ad2eaee`): Penambahan kerangka awal berkas fitur rutinitas mingguan serta penghapusan berkas font duplikat kapital `PlusJakartaSans-*.ttf` dari `res/font/`.
* **Refactor State & Dependensi UI** (`994cb3f`, `029e9ca`): Pemindahan `AuthUiState` dari `AuthViewModel` ke `AuthModels` serta penambahan dependensi `androidx` Material 3.
* **Layer Data & ViewModel Rutinitas** (`9b4a649`, `265a3a6`, `b624729`, `671fe05`): Implementasi model data (`Routine`, `CreateRoutineRequest`, `UpdateRoutineRequest`, `RoutineUiState`, `RoutineConstants`), `RoutineApiService` CRUD, refaktor helper `RetrofitClient`, `RoutineRepository`, serta `RoutineViewModel` & `RoutineViewModelFactory`.
* **Antarmuka Rutinitas, Navigasi & Penyempurnaan Profil** (`7d6b275`, `4f5812e`): Pembuatan `RoutineScreen` (`RoutineCard` & `RoutineFormDialog`), integrasi rute `Routes.ROUTINE` di `NavHostController`, serta pembaruan `ProfileScreen` (avatar DiceBear, layout tombol di bawah dengan scroll konten, dan pemisahan baris mulai/selesai Jam Produktif).

📅 **Minggu 5 (30 Desember 2026)**

* **Layer Data & ViewModel Tugas serta Base URL Vercel** (`c23e299`): Pembuatan `TasksModels`, `TaskApiService`, `TaskRepository`, `TaskViewModel`, serta pembaruan `BASE_URL` di `RetrofitClient` ke server Vercel (`https://dailyplanner-server.vercel.app/`).
* **Antarmuka Linimasa Harian & Penyempurnaan Navigasi** (`a7d119f`): Pembuatan `TimelineScreen` (picker tanggal & jam, `DatePickerField` dengan batas minimal hari ini saat tambah, kunci kategori saat edit, dialog selesai dinamis, dan badge status), integrasi `Routes.TIMELINE` di `NavHostController`, perbaikan double `WindowInsets` pada `TimelineScreen` & `RoutineScreen`, serta navbar compact dan rounded.
* **Perbaikan TokenManager, Autofill & FAB Speed Dial Profil** (`594572d`): Perbaikan urutan inisialisasi `masterKey` dan pemulihan prefs korup di `TokenManager`, penyesuaian `LocalAutofillHighlightColor`, penambahan `imePadding` dan `contentType` autofill di `LoginScreen` & `RegisterScreen`, pemisahan dialog `Ubah Password` dari `Edit Profil`, serta perubahan tombol aksi `ProfileScreen` menjadi expandable FAB Speed Dial.

📅 **Minggu 6 (1 Januari 2027)**

* **Fitur Target Mingguan** (`d9d473b`): Pembuatan `GoalModels`, `GoalApiService`, `GoalRepository`, `GoalDeadlineStore`, `GoalViewModel`, dan `TargetScreen` dengan Week Navigator (`Minggu ke-X` beserta periode tanggal), pengelompokan 4 kategori dengan jumlah item, input deadline wajib untuk `Tugas`, aturan satuan (`task` untuk Tugas/Belajar Mandiri, `menit`/`jam` untuk Lari/Hiburan), `Completion Rate`, dan FAB Speed Dial lingkaran.
* **Fitur Evaluasi, Grafik Tren & Laporan PDF** (`159272c`): Pembuatan `EvaluationModels`, `EvaluationApiService`, `EvaluationRepository`, `EvaluationViewModel`, `EvaluationScreen` (tab `Bulanan AI`, `Mingguan`, `Arsip`, grafik tren 3 bulan, batas bulan selesai untuk evaluasi bulanan, marquee placeholder search), serta `PdfReportHelper` untuk export laporan PDF bulanan lokal tanpa rincian 4 pilar.
* **Layer AI, Helper Foto Bukti & FileProvider** (`26be0db`): Pembuatan `AiModels`, `AiApiService`, `AiRepository`, `AiViewModel`, `ProofPhotoHelper` (kamera & galeri lokal), konfigurasi `FileProvider` (`file_paths.xml` & `AndroidManifest.xml`), serta factory API baru di `RetrofitClient`.
* **Integrasi Linimasa Harian, AI & Sinkronisasi Kontrak** (`069d8a2`): Pembaruan `TimelineScreen` (picker item Tugas & Belajar Mandiri dari Target minggu yang sama dengan batas tanggal/deadline, tautan `goal_id` untuk Lari & Hiburan, tombol `Slot AI` sejajar `Batal`/`Simpan`, dialog Reschedule AI, foto bukti kamera & galeri, hapus chip status pada penyelesaian `Lari`), sinkronisasi nullability `Task` & query param `unscheduled`/`goal_id`, serta perbaikan clear field opsional `location` & `sub_type` saat edit.
* **Perbaikan Ubah Password, Navigasi 5 Tab & Konsistensi UI** (`0879aa2`): Perbaikan alur logout dan pencabutan `refreshToken` + reset biometrik saat ubah password, penambahan tab `Evaluasi` pada Bottom Navigation Bar (`Routes.EVALUATION`), penyeragaman seluruh FAB menjadi `CircleShape`, serta penyamaan lebar seluruh 10 `AlertDialog` (`usePlatformDefaultWidth = false`).
