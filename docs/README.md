# Dokumentasi GoCrawl

GoCrawl adalah aplikasi desktop berbasis **Java 21** dan **Swing (FlatLaf)** untuk mencari artikel ilmiah Indonesia dari **Portal Garuda** dan situs jurnal **OJS 3**, mengecek akreditasi **SINTA**, menyaring data duplikat/tidak lengkap, menyimpannya ke koleksi lokal, serta mengekspor daftar pustaka ke **CSV, JSON, BibTeX (`.bib`), dan RIS (`.ris`)**.

- **Daftar lengkap semua modul:** lihat [modul.md](modul.md).
- **Alur penjelasan & presentasi source code:** lihat [alur-presentasi.md](alur-presentasi.md).

---

## Struktur Paket Source Code

Seluruh kode sumber utama berada di `src/main/java/id/gocrawl/` dan dikelompokkan berdasarkan fungsinya:

```text
src/main/java/id/gocrawl/
├── Main.java                 # Entry point aplikasi desktop
├── model/                    # Struktur data (Article, Journal, CrawlSource)
├── crawler/                  # Mesin pencari Garuda/OJS, ekstraktor metadata, katalog jurnal, & SINTA
├── filter/                   # Sanitasi teks, filter URL, quality gate, & deduplikasi 3 lapis
├── storage/                  # Penyimpanan JSON lokal & ekspor sitasi (.bib / .ris)
└── gui/                      # Antarmuka Swing (FlatLaf), controller pencarian, & koleksi
```

---

## Alur Kerja Aplikasi

```text
Input kata kunci & filter (gui/GoCrawlGui)
                  │
                  ▼
         gui/SearchController (proses background + cache halaman)
           ├──► crawler/GarudaSearchEngine ──► Portal Garuda (/documents)
           └──► crawler/OjsCrawler + MetadataExtractor ──► Situs Jurnal OJS 3
                  │
                  ▼
     crawler/JournalCatalog & SintaResolver ──► data/journals_master.json & data/sinta_cache.json
                  │                             (cek ke web SINTA jika belum ada di cache)
                  ▼
     filter/TextSanitizer, UrlFilter, QualityGate & DeduplicationEngine
                  │
                  ▼
     gui/ArticleTablePanel & DetailInspectorPanel (tabel hasil, detail, & unduh PDF)
           ├──► gui/WorkspaceController + storage/ArticleStorage ──► projects/ & output/
           └──► gui/ArticleExportService & storage/CitationExporter ──► .csv, .json, .bib, .ris
```

### Tahapan Alur

1. **Input Pencarian**
   Pengguna memasukkan kata kunci (dan filter opsional: nama jurnal, penulis, afiliasi, batas minimal SINTA, serta rentang tahun) di `GoCrawlGui`, lalu menekan **Cari**.

2. **Pengambilan Data di Background**
   `SearchController` menjalankan proses pencarian lewat `SwingWorker` supaya tampilan aplikasi tidak *freeze*.
   - **Sumber Garuda:** `GarudaSearchEngine` mengambil hasil dari `/documents` dengan jeda minimal `1,2 detik` antar-request dan retry otomatis (maksimal 3 kali, jeda kelipatan `4 detik`) jika terkena batas akses (`403`/`429`/`5xx`).
   - **Sumber OJS 3:** `OjsCrawler` membaca daftar edisi dari `/issue/archive`, mengambil daftar artikel tiap edisi, lalu membuka halaman masing-masing artikel untuk melengkapi abstrak, DOI, dan tanggal terbit.
   - **Auto-fallback:** Jika sumber yang terdaftar sebagai `garuda` mengembalikan `HTTP 404` pada `/documents`, `SearchController` otomatis mengubah tipenya menjadi `ojs`, menyimpannya ke `data/crawl_sources.txt`, dan mengulang pencarian dengan `OjsCrawler`.

3. **Pencocokan Jurnal & Peringkat SINTA**
   `JournalCatalog` mencocokkan jurnal dari `data/journals_master.json` berdasarkan URL/host OJS atau nama jurnal. Jika peringkat SINTA belum ada di katalog lokal, `SintaResolver` mengecek `data/sinta_cache.json`. Jika belum pernah disimpan, baru dicek langsung ke `sinta.kemdiktisaintek.go.id/journals` dan hasilnya disimpan ke cache.

4. **Pembersihan & Penyaringan**
   Teks dan URL dibersihkan oleh `TextSanitizer` dan `UrlFilter`. Artikel yang tidak lengkap atau tidak sesuai filter ditolak oleh `QualityGate`, sementara artikel ganda dicegah oleh `DeduplicationEngine`.

5. **Tampilan, Koleksi, & Ekspor**
   - Hasil ditampilkan di `ArticleTablePanel`. Saat baris diklik, `DetailInspectorPanel` muncul di kanan untuk menampilkan detail lengkap, link DOI/OJS, abstrak, dan tombol unduh PDF.
   - Artikel bisa disimpan ke **Favorit** atau folder **Koleksi** lokal (`WorkspaceController` + `ArticleStorage`).
   - Daftar artikel bisa diekspor ke `.csv`/`.json` (`ArticleExportService`) serta `.bib`/`.ris` (`CitationExporter`) untuk Zotero, Mendeley, atau EndNote.

---

## Cara Menjalankan & Build

- **Jalankan GUI:** klik dua kali `run-gui.bat` atau jalankan `java -jar gocrawl.jar`.
- **Jalankan Test:** `.\run-tests.ps1` (menjalankan 12 test suite lewat `id.gocrawl.AllTests`).
- **Build Paket:** `.\build-jar.ps1` (membuat `gocrawl.jar`), `.\build-exe.ps1` (membuat `dist/GoCrawl/GoCrawl.exe`), dan `installer.iss` (membuat `dist/GoCrawl-Setup-1.0.1.exe`).
