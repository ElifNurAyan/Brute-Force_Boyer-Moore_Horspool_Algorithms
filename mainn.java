import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;

public class mainn {

	public static void main(String[] args) {
		
		try {
			System.out.println("Please Enter the name of the File: (Please Enter the name with .html) ");
			Scanner scanner=new Scanner(System.in);
			String nameOfFile=scanner.nextLine();
			System.out.println("Please Enter the Pattern: ");
			String pattern=scanner.nextLine();
			String text = Files.readString(Path.of(nameOfFile));
			scanner.close();
			
			System.out.println("---START---");
			System.out.println("file size: " + text.length() + "long");
			System.out.println("pattern: " + pattern);
			System.out.println("---------------------------------------------------\n");
			
			System.out.println("BRUTE FORCE IS WORKING...");
			Bruteforce bf = new Bruteforce();
			
			bf.search(text, pattern);
			
			System.out.println("Pattern:        \"" + pattern + "\"");
			System.out.println("Occurrences:    " + bf.occurences);
			System.out.println("Comparisons:    " + bf.charComp);
			System.out.println("Time:           " + bf.runningTime + " ms");
			System.out.println("Comparisons per occurrence: " + 
                    (bf.occurences > 0 ? bf.charComp / bf.occurences : "N/A"));
			
			bf.highlightFile(text, pattern, "brute_force_output.html");
			System.out.println("done! file is saved as: brute_force_output.html\n");
			
			
			System.out.println("BOYER-MOORE IS WORKING...");
			BoyerMoore bm = new BoyerMoore();
			
			ArrayList<Integer> bmList = bm.search(text, pattern);
			
			StringBuffer bmHtml = bm.printNewFile(text, bmList, pattern);
            Files.writeString(Path.of("output_boyermoore.html"), bmHtml.toString());
            System.out.println("done! file saved as: output_boyermoore.html\n");
            
            System.out.println("HORSPOOL IS WORKING...");
            
            int[] shiftTable = Horspool.buildShiftTable(pattern);
            Horspool.printShiftTable(shiftTable, pattern);
            
            Result horspoolResult = Horspool.horspoolSearch(text, pattern);
			
            Horspool.printResults(horspoolResult, pattern);
			
            Horspool.saveHtmlFile(horspoolResult.highlightedHtmlText, "output_horspool.html");
            System.out.println("done! file saved as: output_horspool.html\n");
			
			
			
			
			
		} catch (IOException e) {
			System.out.println("hata!");
			e.printStackTrace();
		}
		
		
		//single match
//		System.out.println("---test 1---");
//		bruteForceObject.search("<HTML><BODY>WHICH FINALLY HALTS. AT THAT POINT</BODY></HTML>", "AT THAT");
//		printResults(bruteForceObject);
//		
//		//multiple matches
//		System.out.println("---test 2---");
//		bruteForceObject.search("<HTML><BODY>ABC_AT_THAT_XYZ_AT_THAT_END</BODY></HTML>", "AT_THAT");
//		printResults(bruteForceObject);
//		
//		//overlapping matches
//		System.out.println("---test 3---");
//		bruteForceObject.search("<HTML><BODY>AAAAAA</BODY></HTML>", "AAA");
//		printResults(bruteForceObject);
//		
//		//no match
//		System.out.println("---test 4---");
//		bruteForceObject.search("<HTML><BODY>THIS IS A TEST</BODY></HTML>", "XYZ");
//		printResults(bruteForceObject);
		
	}
	
	

}