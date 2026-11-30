# Alur Penjelasan & Presentasi Source Code GoCrawl

Dokumen ini disusun sebagai panduan urutan penjelasan source code GoCrawl untuk kebutuhan presentasi. Alurnya menggunakan pendekatan **top-down mengikuti perjalanan satu kali pencarian** (*end-to-end request flow*), sehingga audiens memahami gambaran besarnya terlebih dahulu sebelum melihat detail implementasi modul inti.

- **Ringkasan sistem & cara build:** lihat [README.md](README.md)
- **Daftar lengkap 26 modul Java:** lihat [modul.md](modul.md)

---

## Slide 1: Peta Arsitektur (Big Picture)

* **Tujuan:** Audiens paham struktur besar proyek sebelum melihat kode.
* **Pembagian 3 Lapisan Utama:**
  1. **UI & Controller (`id.gocrawl.gui`)** — tampilan desktop Swing + FlatLaf dan pengaturan aksi pengguna.
  2. **Core Crawler & Filter (`id.gocrawl.model`, `id.gocrawl.crawler`, `id.gocrawl.filter`)** — model data, pengambilan data Garuda/OJS, cek SINTA, sanitasi, quality gate, dan deduplikasi.
  3. **Storage & Exporter (`id.gocrawl.storage` & `gui/ArticleExportService`)** — penyimpanan koleksi JSON serta ekspor `.bib`, `.ris`, `.csv`, dan `.json`.

### Struktur Folder Modul (`src/main/java/id/gocrawl/`)

```text
src/main/java/id/gocrawl/
├── Main.java                 # Entry point aplikasi
├── model/                    # Article, Journal, CrawlSource
├── crawler/                  # GarudaSearchEngine, GarudaSubject, OjsCrawler, MetadataExtractor, JournalCatalog, SintaResolver, CrawlSourceStore
├── filter/                   # QualityGate, DeduplicationEngine, TextSanitizer, UrlFilter
├── storage/                  # ArticleStorage, CitationExporter
└── gui/                      # GoCrawlGui, SearchController, WorkspaceController, panel tabel/detail, dialog, tema, & ekspor CSV/JSON
```

### Diagram Alur Sistem

```text
[1. UI & Controller (id.gocrawl.gui)]
Input kata kunci & filter (GoCrawlGui)
                  │
                  ▼
         SearchController (SwingWorker + cache halaman)
                  │
[2. Core Crawler & Filter (id.gocrawl.crawler & id.gocrawl.filter)]
           ├──► GarudaSearchEngine ──► Portal Garuda (/documents)
           └──► OjsCrawler + MetadataExtractor ──► Situs Jurnal OJS 3
                  │
                  ▼
     JournalCatalog & SintaResolver ──► data/journals_master.json & data/sinta_cache.json
                  │                     (cek ke web SINTA jika belum ada di cache)
                  ▼
     TextSanitizer, UrlFilter, QualityGate & DeduplicationEngine
                  │
[3. Storage & Exporter (id.gocrawl.storage & gui)]
                  ▼
     ArticleTablePanel & DetailInspectorPanel (tabel hasil, detail, & unduh PDF)
           ├──► WorkspaceController + ArticleStorage ──► projects/ & output/
           └──► ArticleExportService & CitationExporter ──► .csv, .json, .bib, .ris
```

---

## Slide 2: Entry Point & Struktur Data Inti (`Main` & `model/`)

* **Tujuan:** Menunjukkan titik mulai program dan bentuk data seragam yang mengalir antar modul.
* **File yang ditunjukkan:**
  1. [`Main.java`](../src/main/java/id/gocrawl/Main.java) (`main()`) — entry point aplikasi yang langsung meluncurkan GUI melalui `GoCrawlGui.launch()`.
  2. [`model/Article.java`](../src/main/java/id/gocrawl/model/Article.java) — model data utama (`record`) untuk satu artikel dengan 9 field (`title`, `authors`, `year`, `journal`, `url`, `abstractText`, `doi`, `published`, `keywords`).
  3. [`model/Journal.java`](../src/main/java/id/gocrawl/model/Journal.java) — model entitas jurnal untuk katalog lokal dan akreditasi SINTA.
  4. [`model/CrawlSource.java`](../src/main/java/id/gocrawl/model/CrawlSource.java) & [`crawler/CrawlSourceStore.java`](../src/main/java/id/gocrawl/crawler/CrawlSourceStore.java) (`load()`, `save()`) — model dan pembaca/penyimpan daftar sumber pencarian dari `data/crawl_sources.txt`.

---

## Slide 3: Dari Klik "Cari" ke Background Thread (`gui/`)

* **Tujuan:** Menjelaskan bagaimana input pengguna diproses secara asinkron tanpa membuat tampilan desktop *freeze*.
* **File yang ditunjukkan:**
  1. [`gui/GoCrawlGui.java`](../src/main/java/id/gocrawl/gui/GoCrawlGui.java) — jendela utama (`JFrame`) tempat pengguna mengisi kata kunci/filter lalu memicu pencarian (cukup jelaskan peran event-nya, tidak perlu membedah seluruh layout Swing).
  2. [`gui/SearchController.java`](../src/main/java/id/gocrawl/gui/SearchController.java) (`start()`, `loadPage()`) — pengatur eksekusi pencarian di background memakai `SwingWorker`, cache paginasi, pemindaian halaman saat filter SINTA aktif, serta *auto-fallback* sumber `garuda` ke `ojs` bila mendapat `HTTP 404`.

---

## Slide 4: Inti Mesin Crawler (`crawler/`)

* **Tujuan:** Menunjukkan dua strategi pengambilan data dari portal indeks dan situs jurnal langsung.
* **File yang ditunjukkan:**
  1. **Jalur Portal Garuda:**
     * [`crawler/GarudaSearchEngine.java`](../src/main/java/id/gocrawl/crawler/GarudaSearchEngine.java) (`parseDocumentPage()`, `parseArticleItem()`) — mengambil hasil `/documents` dengan jeda minimal `1,2 detik` antar-request, *retry* otomatis saat terkena limit, dan pembersihan judul Garuda.
     * [`crawler/GarudaSubject.java`](../src/main/java/id/gocrawl/crawler/GarudaSubject.java) — pemetaan 40 bidang ilmu Portal Garuda.
  2. **Jalur Jurnal OJS 3:**
     * [`crawler/OjsCrawler.java`](../src/main/java/id/gocrawl/crawler/OjsCrawler.java) — alur bertahap `listIssues()` (`/issue/archive`) -> `parseIssue()` -> `enrich()` (membuka halaman artikel untuk melengkapi abstrak, DOI, dan tanggal terbit).
     * [`crawler/MetadataExtractor.java`](../src/main/java/id/gocrawl/crawler/MetadataExtractor.java) (`extractArticle()`) — mengekstrak metadata dengan memprioritaskan meta tag standar akademik (`citation_*`, `dc.*`, `prism.*`, `og:*`) sebelum *fallback* ke CSS selector.

---

## Slide 5: Pencocokan SINTA, Quality Gate, & Anti-Duplikat (`crawler/` & `filter/`)

* **Tujuan:** Menunjukkan logika penyaringan yang membedakan GoCrawl dari sekadar scraper HTML biasa.
* **File yang ditunjukkan:**
  1. **Katalog Jurnal & SINTA:**
     * [`crawler/JournalCatalog.java`](../src/main/java/id/gocrawl/crawler/JournalCatalog.java) (`matchesSinta()`) — mencocokkan artikel dengan `data/journals_master.json` dan mengecek filter batas minimal SINTA.
     * [`crawler/SintaResolver.java`](../src/main/java/id/gocrawl/crawler/SintaResolver.java) (`resolveInfo()`) — memeriksa akreditasi SINTA ke `sinta.kemdiktisaintek.go.id/journals` jika belum tersedia, lalu menyimpannya ke `data/sinta_cache.json`.
  2. **Sanitasi & Quality Gate:**
     * [`filter/TextSanitizer.java`](../src/main/java/id/gocrawl/filter/TextSanitizer.java) (`cleanTitle()`, `cleanDoi()`, `repairMojibake()`) & [`filter/UrlFilter.java`](../src/main/java/id/gocrawl/filter/UrlFilter.java) (`canonicalizeArticleUrl()`).
     * [`filter/QualityGate.java`](../src/main/java/id/gocrawl/filter/QualityGate.java) (`isValid()`) — menolak artikel kosong (*ghost record*), memvalidasi rentang tahun, dan mencocokkan query kata kunci.
  3. **Deduplikasi 3 Lapis:**
     * [`filter/DeduplicationEngine.java`](../src/main/java/id/gocrawl/filter/DeduplicationEngine.java) (`isDuplicateAndRegister()`) — mencegah duplikasi artikel secara *thread-safe* berdasarkan **(1) URL/Article ID**, **(2) DOI ternormalisasi**, dan **(3) sidik jari judul + nama belakang penulis pertama + tahun**.

---

## Slide 6: Penyimpanan, Ekspor Sitasi, UI Pendukung, & Pengujian (`storage/` & `gui/`)

* **Tujuan:** Menutup alur dari hasil bersih hingga tersimpan ke koleksi lokal, diekspor ke manajer referensi, dan diverifikasi oleh unit test.
* **File yang ditunjukkan:**
  1. **Penyimpanan & Ekspor:**
     * [`gui/WorkspaceController.java`](../src/main/java/id/gocrawl/gui/WorkspaceController.java) & [`storage/ArticleStorage.java`](../src/main/java/id/gocrawl/storage/ArticleStorage.java) (`parseJson()`, `saveJson()`) — menyimpan hasil pencarian default (`output/garuda_search/`), **Favorit**, dan **Koleksi** (`projects/`).
     * [`storage/CitationExporter.java`](../src/main/java/id/gocrawl/storage/CitationExporter.java) (`toBibTeX()`, `toRIS()`) & [`gui/ArticleExportService.java`](../src/main/java/id/gocrawl/gui/ArticleExportService.java) — ekspor ke `.bib`, `.ris`, `.csv`, dan `.json`.
  2. **Komponen UI Pendukung (cukup jelaskan perannya secara ringkas):**
     * [`gui/ArticleTablePanel.java`](../src/main/java/id/gocrawl/gui/ArticleTablePanel.java) — tabel hasil, filter cepat, paginasi, dan menu ekspor.
     * [`gui/DetailInspectorPanel.java`](../src/main/java/id/gocrawl/gui/DetailInspectorPanel.java) — panel detail kanan, badge SINTA, link DOI/OJS, dan unduh PDF.
     * [`gui/CrawlSourcesDialog.java`](../src/main/java/id/gocrawl/gui/CrawlSourcesDialog.java) — dialog pengelolaan sumber pencarian & tes koneksi.
     * [`gui/AcademicTheme.java`](../src/main/java/id/gocrawl/gui/AcademicTheme.java) & [`gui/AcademicIcons.java`](../src/main/java/id/gocrawl/gui/AcademicIcons.java) — tema visual FlatLaf dan ikon SVG Java2D.
  3. **Pengujian:**
     * [`AllTests.java`](../src/test/java/id/gocrawl/AllTests.java) & [`run-tests.ps1`](../run-tests.ps1) — menjalankan 12 test suite otomatis untuk memverifikasi modul-modul inti.

---

## Tips Singkat Saat Presentasi

* **Tunjukkan struktur 5 folder modul terlebih dahulu** (`model`, `crawler`, `filter`, `storage`, `gui`) di IDE agar audiens langsung menangkap pembagian tanggung jawabnya.
* **Hindari membaca kode layout Swing baris per baris** di `GoCrawlGui.java`, `ArticleTablePanel.java`, dan `DetailInspectorPanel.java`; cukup tampilkan aplikasinya saat demo lalu tunjukkan alur controller-nya.
* **Jika ingin menampilkan cuplikan kode di slide**, pilih class yang ringkas dan padat logika seperti [`filter/DeduplicationEngine.java`](../src/main/java/id/gocrawl/filter/DeduplicationEngine.java), [`crawler/OjsCrawler.java`](../src/main/java/id/gocrawl/crawler/OjsCrawler.java), dan [`filter/QualityGate.java`](../src/main/java/id/gocrawl/filter/QualityGate.java).
* **Untuk presentasi kelompok (3 pembicara):**
  * *Pembicara 1:* Slide 1–3 (Arsitektur, `model/`, & `SearchController`).
  * *Pembicara 2:* Slide 4–5 (`crawler/` & `filter/`).
  * *Pembicara 3:* Slide 6 (`storage/`, Ekspor Sitasi, Demo GUI, & Pengujian).
