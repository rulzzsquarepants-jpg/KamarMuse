# MusenatixClone (Proyek Android Siap Build)

Proyek Gradle Android murni Java 17 (tanpa library eksternal) dengan tampilan dan seluruh fitur yang sama persis dengan Musenatix Free v1.0.5.

## Langkah Cepat (Windows)

1. Ekstrak file `MusenatixClone-Project.zip` ini (misalnya ke `Downloads\MusenatixClone`).
2. Buka PowerShell di dalam folder hasil ekstrak tersebut, lalu jalankan:
   ```powershell
   .\rakit_proyek.ps1
   ```
   Skrip otomatis menyalin sisa file Java murni, logo, 5 wallpaper bawaan, ikon `ic_launcher`, dan audio `talk_chime.wav` dari `Downloads\hasil_jadx` tanpa menimpa 8 file Java yang sudah diperbaiki.
3. Build menjadi file `.apk` dengan salah satu cara:
   * **Lewat GitHub Actions (tanpa install Android Studio):** Push seluruh isi folder ini ke repositori GitHub baru -> buka tab **Actions** -> tunggu ~1 menit -> unduh APK di bagian **Artifacts**.
   * **Lewat Android Studio:** Klik **Open** -> pilih folder `MusenatixClone` -> klik **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Ganti Nama Aplikasi / Package Name (Opsional)
* **Package Name (`applicationId`):** Edit `app/build.gradle` baris `applicationId "id.fnatyx.musemulti.custom"`.
* **Nama Aplikasi & Pembuat:** Edit `app/src/main/AndroidManifest.xml` (`android:label`) dan `app/src/main/java/id/fnatyx/musemulti/Brand.java`.
