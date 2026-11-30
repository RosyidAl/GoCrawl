package id.gocrawl.filter;

import java.util.Arrays;
import java.util.Locale;

/**
 * Utilitas pencocokan kata kunci artikel terhadap kueri pencarian.
 */
public final class QualityGate {

    private QualityGate() {}

    /**
     * Mengevaluasi apakah judul, abstrak, atau kata kunci artikel memenuhi kueri pencarian.
     * Mendukung:
     * - Multi-kata kunci alternatif (OR) menggunakan pemisah koma (,) atau operator 'OR' / 'or'.
     * - Token AND / frasa utuh untuk kata majemuk di dalam masing-masing grup alternatif.
     */
    public static boolean matchesKeyword(String title, String abstractText, String keywords, String keywordQuery) {
        if (keywordQuery == null || keywordQuery.isBlank()) return true;

        String t = title == null ? "" : title;
        String a = abstractText == null ? "" : abstractText;
        String k = keywords == null ? "" : keywords;
        String haystack = (t + " " + a + " " + k).toLowerCase(Locale.ROOT);

        // Pisahkan kueri ke dalam grup-grup OR (dipisahkan oleh koma ',' atau operator 'OR')
        String[] orGroups = keywordQuery.split("(?i)\\s*,\\s*|\\s+\\bor\\b\\s+");
        for (String group : orGroups) {
            String cleanGroup = group.strip().toLowerCase(Locale.ROOT);
            if (cleanGroup.isEmpty()) continue;

            // Hapus pembungkus tanda kutip jika ada
            if ((cleanGroup.startsWith("\"") && cleanGroup.endsWith("\"") && cleanGroup.length() > 1)
                    || (cleanGroup.startsWith("'") && cleanGroup.endsWith("'") && cleanGroup.length() > 1)) {
                cleanGroup = cleanGroup.substring(1, cleanGroup.length() - 1).strip();
            }
            if (cleanGroup.isEmpty()) continue;

            // Jika frasa utuh persis ditemukan dalam haystack
            if (haystack.contains(cleanGroup)) {
                return true;
            }

            // Jika terdiri dari beberapa kata, seluruh token kata dalam grup harus ada (AND dalam grup)
            String[] tokens = cleanGroup.split("\\s+");
            if (tokens.length > 1) {
                boolean allTokensPresent = Arrays.stream(tokens)
                        .filter(s -> !s.isBlank())
                        .allMatch(haystack::contains);
                if (allTokensPresent) {
                    return true;
                }
            }
        }

        return false;
    }
}
