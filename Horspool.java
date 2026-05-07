import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Horspool {
    public static Result horspoolSearch(String text, String pattern) {
        long startTime = System.currentTimeMillis();
        long comparisons = 0;

        List<Integer> matches = new ArrayList<>();

        int n = text.length();
        int m = pattern.length();

        if (m > n) { //pattern textten daha uzunsa hiç olmaz
            long endTime = System.currentTimeMillis();
            return new Result(0, 0, (endTime - startTime) / 1000000, text);
        }

        int[] shiftTable = buildShiftTable(pattern); //Shift tablosunu oluştur

        int i = 0;
        while(i<= n-m){
            int j = m-1; //en sağdan başla
            //sağdan sola karşılaştırma
            while(j>= 0) { 
                comparisons++;
                //uymuyosa çık
                if(text.charAt(i+j) != pattern.charAt(j)){
                    break;
                }
                j--;
            }

            if(j == -1){ //tüm karakterler eşleştiyse
                
                matches.add(i);
                i++;
            } else{ // 
                char badChar = text.charAt(i +m-1);
                int shift = shiftTable[badChar];
                i += shift;
            }
        }

        long endTime = System.currentTimeMillis();
        long timeMs = (endTime - startTime);

        String highlightedHtmlText = highlightMatches(text, matches, m);
        return new Result(matches.size(), comparisons, timeMs, highlightedHtmlText);
    }


    public static int[] buildShiftTable(String pattern) {
        int m = pattern.length();
        int[] shiftTable = new int[65536]; //ASCI charları için
        for(int i = 0; i<65536; i++) { //tümünü pattern uzunluğuna ayarlama
            shiftTable[i] = m;
        }
        for(int i = 0; i<m-1; i++) {
            shiftTable[pattern.charAt(i)] = m -i -1;
        }
        return shiftTable;
    }

    public static void printShiftTable(int[] shiftTable, String pattern) {
        System.out.println("------------------------------------------------");
        System.out.println("HORSPOOL SHIFT TABLE");
        System.out.println("Pattern: \"" + pattern + "\" (length: " + pattern.length() + ")");
        
        //pattern içindekileri bul
        boolean[] present = new boolean[65536];
        for (int i = 0; i < pattern.length(); i++) {
            present[pattern.charAt(i)] = true;
        }

        // 1. satır karakter başlıkları
        System.out.print("|");
        for (int i = 0; i < 65536; i++) {
            if (present[i]) {
                System.out.printf(" %c |", (char) i);
            }
        }
        System.out.println(" * |"); //diğer tüm karakterler

        
        // 2. satır shift değerleri 
        System.out.print("|");
        for (int i = 0; i < 65536; i++) {
            if (present[i]) {
                System.out.printf("%2d |", shiftTable[i]);
            }
        }
        // Patternde olmayanların shift değeri pattern uzunlugu
        System.out.printf("%2d |\n", pattern.length());

        
    }

    public static void printResults(Result result, String pattern) {
        System.out.println("------------------------------------------------");
        System.out.println("\n----------------HORSPOOL RESULTS----------------");
        System.out.println("Pattern:        \"" + pattern + "\"");
        System.out.println("Occurrences:    " + result.occurrences);
        System.out.println("Comparisons:    " + result.comparisons);
        System.out.println("Time:           " + result.timeMs + " ms");
        System.out.println("Comparisons per occurrence: " + 
                          (result.occurrences > 0 ? result.comparisons / result.occurrences : "N/A"));
    }
    /*public static String escapeHtml(String source) {
        if (source == null) return "";
        return source.replace("&", "&amp;")
                     .replace("<", "&lt;")
                     .replace(">", "&gt;");
    }*/

    /*public static String highlightMatches(String text, List<Integer> matches, int patternLength) {
        if (matches.isEmpty()) {
            return text;
        }
        List<Integer> sorted = new ArrayList<>(matches);
        Collections.sort(sorted);

        //overlappingleri birleştir
        List<int[]> mergedRanges = new ArrayList<>();
        for (int pos : sorted) {
            if (mergedRanges.isEmpty() || pos > mergedRanges.get(mergedRanges.size() - 1)[1]) {
                mergedRanges.add(new int[]{pos, pos + patternLength});
            } else {
                // Overlapping var rangei genişlet
                int[] last = mergedRanges.get(mergedRanges.size() - 1);
                last[1] = Math.max(last[1], pos + patternLength);
            }
        }

        StringBuilder result = new StringBuilder();
        int lastPos = 0;
        
        for (int[] range : mergedRanges) {
            // Araya giren normal metni zararsızlaştırarak ekle
            result.append(escapeHtml(text.substring(lastPos, range[0])));
            
            // Mark tag'ini GERÇEK html olarak ekle, ama içindeki eşleşen metni zararsızlaştır
            result.append("<mark>")
                  .append(escapeHtml(text.substring(range[0], range[1])))
                  .append("</mark>");
            
            lastPos = range[1];
        }
        // Geriye kalan son kısmı zararsızlaştırarak ekle
        result.append(escapeHtml(text.substring(lastPos)));
        
        return result.toString();
    }*/
   public static String highlightMatches(String text, List<Integer> matches, int patternLength) {
        if (matches.isEmpty()) {
            return text;
        }
        List<Integer> sorted = new ArrayList<>(matches);
        Collections.sort(sorted);

        // Overlapping eşleşmeleri birleştir
        List<int[]> mergedRanges = new ArrayList<>();
        for (int pos : sorted) {
            if (mergedRanges.isEmpty() || pos > mergedRanges.get(mergedRanges.size() - 1)[1]) {
                mergedRanges.add(new int[]{pos, pos + patternLength});
            } else {
                int[] last = mergedRanges.get(mergedRanges.size() - 1);
                last[1] = Math.max(last[1], pos + patternLength);
            }
        }

        StringBuilder result = new StringBuilder();
        int lastPos = 0;
        
        for (int[] range : mergedRanges) {
            result.append(text, lastPos, range[0]); // Orijinal html etiketleri bozulmadan ekleniyor
            result.append("<mark>").append(text, range[0], range[1]).append("</mark>"); // sadece eşleşmeye mark atılıyor
            lastPos = range[1];
        }
        result.append(text.substring(lastPos)); // Kalan tüm text ekleniyor
        
        return result.toString();
    }

    public static void saveHtmlFile(String content, String filePath) throws IOException {
        String fullHtml = content;
        /*if (!content.toLowerCase().contains("<html")) {
            fullHtml = "<!DOCTYPE html>\n<html>\n<head>\n<meta charset=\"UTF-8\">\n" +
                      "<title>Horspool Search Results</title>\n" +
                      "<style>mark { background-color: #ce1185; color: black; padding: 0 2px; border-radius: 3px; }</style>\n" +
                      "</head>\n<body>\n<pre>\n" + content + "\n</pre>\n</body>\n</html>";
        }*/

        String styleTag = "<style>mark { background-color: #ce1185; color: black; padding: 0 2px; border-radius: 3px; }</style>\n";
        // Orijinal dosyanın </head>etiketinden hemen önce mark 
        if (fullHtml.toLowerCase().contains("</head>")) {
            
            
            fullHtml = fullHtml.replaceAll("(?i)</head>", styleTag + "</head>");
        } 
        // eğer <head> yok ama <html> varsa style html etiketinin hemen altına koy
        else if (fullHtml.toLowerCase().contains("<html")) {
            fullHtml = fullHtml.replaceAll("(?i)<html[^>]*>", "$0\n" + styleTag);
        }
        // hiçbir html etiketi yoksa style en başa 
        else {
            fullHtml = styleTag + fullHtml;
        }

        Files.write(Paths.get(filePath), fullHtml.getBytes("UTF-8"));
    }
}