package id.gocrawl.filter;

import id.gocrawl.model.Article;

import static id.gocrawl.TestSupport.*;

public class QualityGateTest {

    public static void run() {
        System.out.println("\n[TEST SUITE] QualityGateTest");

        Article validArticle = new Article(
                "Penerapan Machine Learning untuk Klasifikasi Teks Ilmiah",
                "Ahmad Rosyid; Budi Santoso",
                "2023",
                "Jurnal Sistem Cerdas",
                "https://ejournal.example.org/article/view/101",
                "Penelitian ini menganalisis algoritma supervised learning pada korpus bahasa Indonesia.",
                "10.1234/jsc.2023.101",
                "2023-05-15",
                "machine learning, text classification, nlp"
        );

        // Pencocokan Kata Kunci (Multi-keyword OR, AND, dan kolom keywords)
        assertTrue("Cocok dengan frasa di judul",
                QualityGate.matchesKeyword(validArticle.title(), validArticle.abstractText(), validArticle.keywords(), "machine learning"));
        assertTrue("Cocok dengan varian alternatif OR (koma)",
                QualityGate.matchesKeyword(validArticle.title(), validArticle.abstractText(), validArticle.keywords(), "deep learning, machine learning"));
        assertTrue("Cocok dengan varian alternatif OR (operator)",
                QualityGate.matchesKeyword(validArticle.title(), validArticle.abstractText(), validArticle.keywords(), "robotika OR supervised learning"));
        assertTrue("Cocok dengan token pada kolom keywords",
                QualityGate.matchesKeyword(validArticle.title(), validArticle.abstractText(), validArticle.keywords(), "text classification"));
        assertFalse("Tidak cocok dengan kata kunci di luar artikel",
                QualityGate.matchesKeyword(validArticle.title(), validArticle.abstractText(), validArticle.keywords(), "astronomi"));
    }
}
