public class Result {
    int occurrences;
    long comparisons;
    long timeMs;
    String highlightedHtmlText;

    Result(int occurrences, long comparisons, long timeMs, String highlightedHtmlText){
        this.occurrences = occurrences;
        this.comparisons = comparisons;
        this.timeMs = timeMs;
        this.highlightedHtmlText = highlightedHtmlText;
    }
} 
