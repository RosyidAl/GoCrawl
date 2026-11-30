package id.gocrawl.gui;

import id.gocrawl.crawler.JournalCatalog;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static id.gocrawl.TestSupport.*;

public class SearchControllerTest {

    public static void run() {
        System.out.println("\n[TEST SUITE] SearchControllerTest");

        SearchController.Request request = new SearchController.Request("  machine learning  ", null, null, null, 0);
        assertEquals("Keyword request harus dinormalisasi", "machine learning", request.keyword());
        assertEquals("SINTA default harus ALL", "ALL", request.sintaRank());
        assertEquals("Ukuran halaman minimum harus satu", 1, request.pageSize());

        List<String> events = new ArrayList<>();
        SearchController.Listener listener = new SearchController.Listener() {
            public void onStarted(String status) { events.add("started"); }
            public void onProgress(String status) { events.add("progress"); }
            public void onFinished() { events.add("finished"); }
            public void onPageLoaded(SearchController.Page page) { events.add("page"); }
            public void onCancelled() { events.add("cancelled"); }
            public void onFailure(String message) { events.add("failure"); }
            public void onSourceUnavailable() { events.add("unavailable"); }
            public void onSourceFallback(String message) { events.add("fallback"); }
        };

        SearchController controller = new SearchController(
                new JournalCatalog(), new ArrayList<>(), Path.of("target", "test-sources.txt"), listener);
        controller.start(request);
        assertTrue("Sumber kosong harus menghasilkan event unavailable", events.contains("unavailable"));
        assertFalse("Controller tanpa sumber tidak boleh menjalankan worker", controller.isRunning());
        assertEquals("Halaman awal kosong harus stabil", 0, controller.visiblePage().articles().size());

        // Uji Request dengan Nama Penulis saja (tanpa kata kunci utama)
        SearchController.Request authorOnlyReq = new SearchController.Request(
                "", "", "  Romi Satria Wahono  ", "", "ALL", null, null, 10);
        assertTrue("Pencarian penulis saja harus dianggap punya input kueri", authorOnlyReq.hasQueryInput());
        assertTrue("Pencarian penulis harus mengaktifkan pemindaian terfilter", authorOnlyReq.requiresFilteredScan());
        assertEquals("Nama penulis ternormalisasi", "Romi Satria Wahono", authorOnlyReq.author());

        // Uji validasi try-catch GoCrawlGui.validateSearchInputs
        boolean emptyThrew = false;
        try {
            GoCrawlGui.validateSearchInputs("", "", "", "");
        } catch (IllegalArgumentException ex) {
            emptyThrew = true;
        }
        assertTrue("Semua kolom kosong harus melempar IllegalArgumentException", emptyThrew);

        boolean affilOnlyThrew = false;
        try {
            GoCrawlGui.validateSearchInputs("", "", "", "Universitas Brawijaya");
        } catch (IllegalArgumentException ex) {
            affilOnlyThrew = true;
        }
        assertTrue("Hanya mengisi Afiliasi tanpa kata kunci utama harus melempar IllegalArgumentException", affilOnlyThrew);

        boolean journalOnlyThrew = false;
        try {
            GoCrawlGui.validateSearchInputs("", "Jurnal Sistem Informasi", "", "");
        } catch (IllegalArgumentException ex) {
            journalOnlyThrew = true;
        }
        assertTrue("Hanya mengisi Jurnal tanpa kata kunci utama harus melempar IllegalArgumentException", journalOnlyThrew);

        boolean authorOnlyThrew = false;
        try {
            GoCrawlGui.validateSearchInputs("", "", "B. Suhartono", "");
        } catch (IllegalArgumentException ex) {
            authorOnlyThrew = true;
        }
        assertFalse("Mengisi Nama Penulis saja harus lolos validasi tanpa exception", authorOnlyThrew);

        boolean fullSpecificThrew = false;
        try {
            GoCrawlGui.validateSearchInputs("machine learning", "Teknologi", "Wahono", "Universitas Brawijaya");
        } catch (IllegalArgumentException ex) {
            fullSpecificThrew = true;
        }
        assertFalse("Kombinasi lengkap kata kunci + filter spesifik harus lolos validasi", fullSpecificThrew);
    }
}
