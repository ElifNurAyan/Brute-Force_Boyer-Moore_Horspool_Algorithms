import java.util.ArrayList;
import java.util.HashSet;

class BoyerMoore {
	
	int[] badTable(String pattern) {
	   char ch;
	   int[] badTable = new int[65536];
	   int value;
	   
	   for (int i=0;i<=pattern.length()-2;i++) {
		   ch=pattern.charAt(i);
		   value=pattern.length()-1-i;
		   badTable[ch]=value;	   
	   }
	   
	  for(int i=0;i<badTable.length;i++) {
		 if(badTable[i]==0) {
			 badTable[i]=pattern.length();
		 }
	  }
	  
	  return badTable;
	  
	}
	
	void printBadTable(String pattern, int[] table) {
		boolean isPrinted[] = new boolean[65536];
		
		for(int i=0;i<pattern.length();i++) {
			if(isPrinted[pattern.charAt(i)]) {
				continue;		
			}
			else {
				System.out.println("Char: " + pattern.charAt(i) + " = " + table[pattern.charAt(i)]);
				isPrinted[pattern.charAt(i)]=true;
			}
		}
		
		System.out.println("Others: "+ pattern.length());
		
	}
	
	int[] goodTable(String pattern) {
	    int length = pattern.length();
	    int goodTable[] = new int[length];
	    int value;
	    boolean isFound;
	    String suffix;
	    String prefix;
	    String searched;

	    for (int i = 1; i < length; i++) {
	        isFound = false;
	        suffix = pattern.substring(length - i);
	        for (int j = length - i - 1; j >= 0; j--) {
	            searched = pattern.substring(j, j + i);
	            if (suffix.equals(searched)) {
	                if (j == 0 || pattern.charAt(j - 1) != pattern.charAt(length - i - 1)) {
	                    value = length - i - j;
	                    goodTable[i] = value;
	                    isFound = true;
	                    break;
	                }
	            }
	        }

	        if (!isFound) {
	            for (int k = i - 1; k >= 1; k--) {
	                prefix = suffix.substring(i - k); 
	                searched = pattern.substring(0, k);
	                if (prefix.equals(searched)) {
	                    goodTable[i] = length - k;
	                    isFound = true;
	                    break;
	                }
	            }
	        }

	        if (!isFound) {
	            goodTable[i] = length;
	        }
	    }

	    return goodTable;
	}
	
	void printGoodTable(String pattern,int[] table) {
		String printed;
		for(int i=1;i<table.length;i++) {
			printed=pattern.substring(table.length-i);
			System.out.println(printed +" -> "+ table[i]);
			
		}
		
	}
	
	void printAll(String pattern, int[] goodTable, int[] badTable, int comparison, int match,ArrayList<Integer> index, long time) {
		System.out.println("Pattern is: "+pattern);
		System.out.println();
		System.out.println("Bad Table: ");
		printBadTable(pattern,badTable);
		System.out.println();
		System.out.println("Good Table: ");
		printGoodTable(pattern,goodTable);
		System.out.println();
		System.out.println("Pattern:        \"" + pattern + "\"");
		System.out.println("Occurrences:    " + match);
		System.out.println("Comparisons:    " + comparison);
		System.out.println("Time:           " + time + " ms");
		System.out.println("Comparisons per occurrence: " + 
                (match > 0 ? comparison / match : "N/A"));
	}
	
	ArrayList<Integer> search (String text, String pattern){
		ArrayList<Integer> list =new ArrayList<>();
		int[] badTable =badTable(pattern);
		int[] goodTable=goodTable(pattern);
		int comparison=0;
		int match=0;
		int shiftk;
		int shift=0;
		int shiftbad=0;
		int shiftbadtable;
		int textlength=text.length();
		int patternlength=pattern.length();
		long start=System.currentTimeMillis();
		for(int i=0;i<=textlength-patternlength;i++) {
			for(int j=patternlength-1;j>=0;j--) {
					comparison++;
					if(!(pattern.charAt(j)==text.charAt(i+j))) {
						shiftk=patternlength-j-1;
						shiftbadtable= badTable[text.charAt(i+j)];
						shiftbad = Math.max((shiftbadtable-shiftk), 1);
						shift=Math.max(shiftbad,goodTable[(patternlength-1-j)]);
						i=i+shift-1;
						break;
					}
					if(j==0) {
						match++;
						list.add(i+j);
						break;
					}
					
			}
		}
		long end =System.currentTimeMillis();
		long time=end-start;
		
		
		printAll(pattern,goodTable,badTable,comparison,match,list,time);
		
		return list;
		
	}
	
	StringBuffer printNewFile(String text,ArrayList<Integer> index,String pattern) {
		StringBuffer newFile=new StringBuffer();
		HashSet<Integer> set = new HashSet<>(index);

		for(int i=0;i<text.length();i++) {
			if(set.contains(i)) {
				newFile.append("<mark>");
				newFile.append(text.substring(i, i + pattern.length()));
				newFile.append("</mark>");
				i=i+pattern.length()-1;	
			}
			else {
				newFile.append(text.charAt(i));
			}
		}
			
		return newFile;
	}
	
	
	
}