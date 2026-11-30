# GoCrawl

Aplikasi desktop Java (Swing) untuk mencari, menyaring, dan mengumpulkan artikel jurnal ilmiah Indonesia dari Portal Garuda dan situs jurnal berbasis OJS.

## Dokumen Proyek Akhir

- **Makalah:** [Makalah_Kelompok09.pdf](makalah/Makalah_Kelompok09.pdf)
- **Slide Presentasi:** [PPT_Kelompok09.pdf](presentasi/PPT_Kelompok09.pdf)

## Fitur Utama

- **Pencarian Portal Garuda & OJS:** Mencari artikel dari Portal Garuda sebagai sumber utama, atau menambahkan situs jurnal OJS lain lewat menu *Katalog > Kelola Sumber Crawl*.
- **Filter Pencarian:** Menyaring hasil berdasarkan kata kunci, nama penulis, nama jurnal, afiliasi/institusi, rentang tahun terbit, dan batas minimal akreditasi SINTA (S1–S6).
- **Info Akreditasi SINTA & Bidang Ilmu:** Menampilkan peringkat SINTA dan asal institusi menggunakan katalog lokal (`data/journals_master.json`) dengan pengecekan cadangan ke SINTA yang hasilnya disimpan di `data/sinta_cache.json`.
- **Favorit & Koleksi:** Menyimpan artikel ke daftar Favorit atau folder koleksi buatan sendiri di sidebar.
- **Ekspor Data & Sitasi:** Mengekspor daftar artikel ke format **CSV**, **JSON**, **BibTeX (`.bib`)**, dan **RIS (`.ris`)**.

## Instalasi & Cara Menggunakan

Unduh langsung dari [GitHub Releases v1.0.2](https://github.com/RosyidAl/GoCrawl/releases/tag/v1.0.2):

- **Windows (tanpa perlu install Java):** Unduh dan jalankan [GoCrawl-Setup-1.0.2.exe](https://github.com/RosyidAl/GoCrawl/releases/download/v1.0.2/GoCrawl-Setup-1.0.2.exe) lalu ikuti langkah instalasi.
- **Manual / Lintas OS (butuh Java 21+):** Unduh [gocrawl.jar](https://github.com/RosyidAl/GoCrawl/releases/download/v1.0.2/gocrawl.jar) lalu jalankan:
  ```bash
  java -jar gocrawl.jar
  ```

## Menjalankan & Membangun dari Source Code

Prasyarat: **JDK 21** atau lebih baru (dependensi `jsoup` dan `flatlaf` sudah tersedia di folder `lib/`).

```powershell
# Jalankan aplikasi GUI (otomatis compile jika ada perubahan)
.\run-gui.bat

# Jalankan seluruh unit test
.\run-tests.ps1

# Build gocrawl.jar
.\build-jar.ps1

# Build GoCrawl.exe (membutuhkan jpackage dari JDK 21)
.\build-exe.ps1
```

## Struktur Proyek

```text
GoCrawl/
├── src/main/java/id/gocrawl/
│   ├── Main.java         # Entry point aplikasi
│   ├── crawler/          # Pengambilan data Garuda & OJS, katalog jurnal, resolver SINTA, sumber crawl
│   ├── filter/           # Pembersihan teks (TextSanitizer) dan pencocokan kata kunci (QualityGate)
│   ├── gui/              # Antarmuka Swing, controller pencarian & koleksi, dialog, layanan ekspor
│   ├── model/            # Struktur data (Article, Journal, CrawlSource)
│   └── storage/          # Penyimpanan koleksi lokal dan ekspor format sitasi (BibTeX/RIS)
├── src/test/java/        # Unit test
├── data/                 # Katalog jurnal lokal, cache SINTA, dan daftar sumber crawl
├── lib/                  # Library pihak ketiga (Jsoup & FlatLaf)
├── makalah/              # Makalah proyek akhir (Makalah_Kelompok09.pdf)
└── presentasi/           # Slide presentasi (PPT_Kelompok09.pdf)
```
