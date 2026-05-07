import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Bruteforce {
		
		public int occurences = 0;
		public long charComp = 0;
		public long runningTime = 0;
		
		public List<Integer> matchIndices = new ArrayList<>();
		
		public void search (String text, String pattern) {
			int n=text.length();
			int m=pattern.length();
			matchIndices.clear();
			
			long startTime = System.currentTimeMillis();
			
			for (int i=0;i<=n-m;i++) {
				int j= 0;
				
				while (j<m) {
					charComp++;
					
					if(text.charAt(i+j) != pattern.charAt(j)) {
						break;
					}
					j++;
				}
				
				if (j==m) {
					occurences++;
					matchIndices.add(i);
				}
			}
			
			long endTime = System.currentTimeMillis();
			runningTime = endTime-startTime;
		}
		
		public void highlightFile (String originalText, String pattern, String outputFileName) {
			StringBuilder highlightedText = new StringBuilder();
			int currentIndex = 0;
			int m = pattern.length();
			
			for (int matchIndex : matchIndices) {
				
				if (matchIndex >= currentIndex) {
					highlightedText.append(originalText.substring(currentIndex,matchIndex));
					
					highlightedText.append("<mark>").append(pattern).append("</mark>");
					
					currentIndex = matchIndex + m;
					
				}
			}
			
			if (currentIndex < originalText.length()) {
				highlightedText.append(originalText.substring(currentIndex));
			}
			
			try (FileWriter writer = new FileWriter(outputFileName)){
				writer.write(highlightedText.toString());
				System.out.println("highlighted file successfully saved as: " + outputFileName);
				
			} catch (IOException e) {
				System.out.println("error writing highlighted file.");
				e.printStackTrace();
			}
			
			
		}
	

}
