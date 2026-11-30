# Daftar Modul GoCrawl

Dokumen ini membahas seluruh **26 modul (kelas Java)** di `src/main/java/id/gocrawl/` yang terbagi ke dalam subpaket `model`, `crawler`, `filter`, `storage`, `gui`, serta entry point `Main`.

---

## 1. Modul Model Data (`id.gocrawl.model`)

### `Article`
- **File:** `src/main/java/id/gocrawl/model/Article.java`
- **Fungsi:** Model data (`record`) untuk satu artikel dengan 9 field: `title`, `authors`, `year`, `journal`, `url`, `abstractText`, `doi`, `published`, dan `keywords`.

### `Journal`
- **File:** `src/main/java/id/gocrawl/model/Journal.java`
- **Fungsi:** Model data (`record`) untuk satu entri jurnal di `JournalCatalog` dengan 13 field (`id`, `name`, `publisher`, `garudaId`, `coreSubject`, `subjectId`, `subjectName`, `sintaRank`, `ojsUrl`, `oaiUrl`, `issn`, `eissn`, `isActive`).

### `CrawlSource`
- **File:** `src/main/java/id/gocrawl/model/CrawlSource.java`
- **Fungsi:** Model data (`record`) untuk satu sumber pencarian (`name`, `baseUrl`, `type` Garuda/OJS, `enabled`, `builtin`).

---

## 2. Modul Pencarian, Crawler, & SINTA (`id.gocrawl.crawler`)

### `GarudaSearchEngine`
- **File:** `src/main/java/id/gocrawl/crawler/GarudaSearchEngine.java`
- **Fungsi:** Mengambil dan mem-parsing hasil pencarian artikel dari Portal Garuda (`/documents`).
- **Detail:**
  - Memberi jeda minimal `1,2 detik` antar-request agar tidak diblokir server.
  - Melakukan retry otomatis hingga 3 kali (jeda kelipatan `4 detik`) jika mendapat status HTTP `403`, `429`, atau `5xx`.
  - Mem-parsing elemen `.article-item`, membersihkan judul Garuda yang sering terduplikasi, lalu memfilter hasil berdasarkan tahun, SINTA, dan bidang ilmu.

### `OjsCrawler`
- **File:** `src/main/java/id/gocrawl/crawler/OjsCrawler.java`
- **Fungsi:** Mengambil data artikel langsung dari situs jurnal berbasis OJS 3.
- **Detail:**
  - `listIssues()` mengambil daftar link edisi dari halaman `/issue/archive`.
  - `parseIssue()` membaca daftar artikel (`.obj_article_summary`) di tiap edisi dan membuang akhiran URL galley/PDF.
  - `enrich()` membuka halaman artikel satu per satu untuk melengkapi tahun, DOI, abstrak, dan kata kunci.

### `MetadataExtractor`
- **File:** `src/main/java/id/gocrawl/crawler/MetadataExtractor.java`
- **Fungsi:** Mengekstrak metadata artikel dari HTML halaman jurnal OJS menggunakan Jsoup.
- **Detail:** Memprioritaskan meta tag standar akademik (`citation_*`, `dc.*`, `prism.*`, `og:*`) sebelum mengambil dari selector CSS halaman, supaya tetap jalan meski tampilan web tiap jurnal berbeda-beda.

### `JournalCatalog`
- **File:** `src/main/java/id/gocrawl/crawler/JournalCatalog.java`
- **Fungsi:** Mengelola database jurnal lokal dari `data/journals_master.json`.
- **Detail:** Mencocokkan artikel dengan jurnal lewat URL/host OJS atau nama jurnal, mengambil informasi penerbit & bidang ilmu, mengecek filter minimal SINTA (`matchesSinta`), dan memanggil `SintaResolver` jika peringkat SINTA belum ada di katalog lokal.

### `SintaResolver`
- **File:** `src/main/java/id/gocrawl/crawler/SintaResolver.java`
- **Fungsi:** Mengecek peringkat akreditasi jurnal (`S1`–`S6` atau `Scopus`) ke situs SINTA (`sinta.kemdiktisaintek.go.id/journals`).
- **Detail:** Menggunakan cache lokal di `data/sinta_cache.json`. Jika jurnal sudah ada di cache, hasilnya langsung dipakai tanpa request ulang. Jurnal yang tidak ditemukan di SINTA tetap disimpan dengan tanda `-` supaya tidak dicari berulang kali.

### `GarudaSubject`
- **File:** `src/main/java/id/gocrawl/crawler/GarudaSubject.java`
- **Fungsi:** Menyimpan daftar pemetaan 40 bidang ilmu Portal Garuda beserta kode angka, nama Inggris, dan padanan bahasa Indonesianya.

### `CrawlSourceStore`
- **File:** `src/main/java/id/gocrawl/crawler/CrawlSourceStore.java`
- **Fungsi:** Membaca dan menyimpan daftar sumber pencarian ke `data/crawl_sources.txt` (format dipisah tanda `|`). Jika file belum ada atau kosong, otomatis menyediakan sumber default Portal Garuda.

---

## 3. Modul Validasi & Pembersihan (`id.gocrawl.filter`)

### `QualityGate`
- **File:** `src/main/java/id/gocrawl/filter/QualityGate.java`
- **Fungsi:** Memvalidasi apakah sebuah artikel layak ditampilkan dan disimpan.
- **Detail:**
  - Menolak judul kosong atau judul tidak valid (`View of`, `Tampilan`).
  - Menolak artikel kosong (*ghost record*) yang tidak punya penulis, abstrak, maupun DOI sekaligus.
  - Mengecek kesesuaian rentang tahun dan kata kunci pencarian (mendukung `OR`/koma, frasa bertanda kutip, dan `AND`).

### `DeduplicationEngine`
- **File:** `src/main/java/id/gocrawl/filter/DeduplicationEngine.java`
- **Fungsi:** Mencegah artikel yang sama masuk berulang kali secara *thread-safe*.
- **Detail:** Pengecekan dilakukan dalam 3 tahap:
  1. URL utama & ID artikel.
  2. DOI yang sudah dibersihkan.
  3. Kombinasi judul bersih + nama belakang penulis pertama + tahun terbit.

### `TextSanitizer`
- **File:** `src/main/java/id/gocrawl/filter/TextSanitizer.java`
- **Fungsi:** Membersihkan teks hasil scraping dari entitas HTML, spasi ganda, karakter rusak (*mojibake*), awalan judul `View of`/`Tampilan`, serta menormalkan format DOI.

### `UrlFilter`
- **File:** `src/main/java/id/gocrawl/filter/UrlFilter.java`
- **Fungsi:** Memastikan URL artikel OJS mengarah ke halaman utama artikel (`/article/view/<id>`), bukan link galley atau unduhan PDF, serta menyeragamkan format URL.

---

## 4. Modul Penyimpanan & Ekspor (`id.gocrawl.storage` & `gui`)

### `ArticleStorage`
- **File:** `src/main/java/id/gocrawl/storage/ArticleStorage.java`
- **Fungsi:** Membaca dan menyimpan daftar artikel ke file `articles.json` serta memindai folder koleksi lokal.
- **Detail:** Parser JSON-nya membaca karakter per karakter (tanpa regex rekursif) sehingga aman dari `StackOverflowError` saat memproses abstrak yang sangat panjang.

### `CitationExporter`
- **File:** `src/main/java/id/gocrawl/storage/CitationExporter.java`
- **Fungsi:** Mengekspor daftar artikel ke format sitasi standar **BibTeX (`.bib`)** dan **RIS (`.ris`)** agar bisa langsung diimpor ke Zotero, Mendeley, atau EndNote.

### `ArticleExportService`
- **File:** `src/main/java/id/gocrawl/gui/ArticleExportService.java`
- **Fungsi:** Mengekspor daftar artikel yang tampil di tabel ke format **CSV** dan **JSON**, lengkap dengan kolom tambahan penerbit/asal jurnal dari `JournalCatalog`.

---

## 5. Modul Antarmuka Desktop & Controller (`id.gocrawl` & `id.gocrawl.gui`)

### `Main`
- **File:** `src/main/java/id/gocrawl/Main.java`
- **Fungsi:** Entry point aplikasi desktop yang membuka GUI lewat `GoCrawlGui.launch()`.

### `GoCrawlGui`
- **File:** `src/main/java/id/gocrawl/gui/GoCrawlGui.java`
- **Fungsi:** Jendela utama (`JFrame`) yang menyusun seluruh layout GUI dan menghubungkan semua aksi pengguna ke controller.
- **Detail:**
  - **Bagian pencarian:** input kata kunci, tombol **Cari** (berubah jadi **Stop** saat proses berjalan), filter jurnal & penulis, serta tombol **Pencarian Lanjutan** untuk membuka filter tambahan (afiliasi, peringkat SINTA, rentang tahun).
  - **Sidebar kiri:** navigasi **Hasil Pencarian**, **Favorit**, daftar folder **Koleksi**, dan tombol pengaturan sumber pencarian.
  - **Area konten:** tabel artikel di tengah dan panel detail di kanan (tersembunyi saat belum ada baris dipilih; muncul dengan rasio `68 : 32` saat artikel diklik).
  - **Shortcut:** `Ctrl+K` (fokus pencarian), `Ctrl+1` (buka Hasil Pencarian), `Ctrl+S` (simpan hasil ke JSON), `Esc` (tutup filter lanjutan / lepas fokus input).

### `SearchController`
- **File:** `src/main/java/id/gocrawl/gui/SearchController.java`
- **Fungsi:** Mengatur eksekusi pencarian di background (`SwingWorker`), cache paginasi, pemindaian halaman saat filter SINTA aktif, serta *auto-fallback* sumber `garuda` ke `ojs` bila terkena `HTTP 404`.

### `WorkspaceController`
- **File:** `src/main/java/id/gocrawl/gui/WorkspaceController.java`
- **Fungsi:** Mengelola folder penyimpanan lokal untuk hasil pencarian default (`output/garuda_search/`), **Favorit** (`projects/Favorit/`), dan folder **Koleksi** (`projects/<nama>/`), termasuk membuat/menghapus koleksi dan mencegah duplikat artikel di dalam koleksi.

### `ArticleTablePanel`
- **File:** `src/main/java/id/gocrawl/gui/ArticleTablePanel.java`
- **Fungsi:** Panel tabel hasil artikel di bagian tengah. Menyediakan filter teks cepat (*real-time*) + tombol reset filter, navigasi halaman, pilihan jumlah baris per halaman (`10`/`20`/`25`/`50`), menu klik kanan, dan dropdown **Ekspor**.

### `DetailInspectorPanel`
- **File:** `src/main/java/id/gocrawl/gui/DetailInspectorPanel.java`
- **Fungsi:** Panel detail di sisi kanan yang muncul saat baris tabel diklik. Menampilkan metadata lengkap, badge SINTA, abstrak, link DOI/OJS yang bisa dibuka di browser, tombol tutup (`x`), dan tombol **Unduh PDF** dari halaman jurnal.

### `CrawlSourcesDialog`
- **File:** `src/main/java/id/gocrawl/gui/CrawlSourcesDialog.java`
- **Fungsi:** Dialog untuk mengelola sumber pencarian: menambah URL portal baru, tes koneksi, deteksi otomatis tipe Garuda/OJS, mengaktifkan/menonaktifkan sumber, dan menghapus sumber kustom.

### `AcademicTheme`
- **File:** `src/main/java/id/gocrawl/gui/AcademicTheme.java`
- **Fungsi:** Pengaturan tema visual di atas FlatLaf (palet warna, font `Inter`/`Segoe UI`, spacing, dan warna badge SINTA `S1`–`S6` / `Scopus`).

### `AcademicIcons`
- **File:** `src/main/java/id/gocrawl/gui/AcademicIcons.java`
- **Fungsi:** Menggambar ikon antarmuka secara langsung memakai Java2D dari path SVG (Lucide Icons) agar tetap tajam di layar HiDPI tanpa file gambar terpisah.
