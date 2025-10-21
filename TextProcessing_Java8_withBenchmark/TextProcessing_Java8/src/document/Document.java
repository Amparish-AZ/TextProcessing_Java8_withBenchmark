package document;

import java.util.*;
import java.util.regex.*;

/**
 * An abstract class that represents a text document
 * and provides methods for tokenization and readability.
 * Java 8 compatible.
 */
public abstract class Document {

    private String text;

    protected Document(String text) {
        this.text = text;
    }

    /** Return the list of tokens that match the regex pattern. */
    protected List<String> getTokens(String pattern) {
        ArrayList<String> tokens = new ArrayList<>();
        Pattern tokSplitter = Pattern.compile(pattern);
        Matcher m = tokSplitter.matcher(text);
        while (m.find()) {
            tokens.add(m.group());
        }
        return tokens;
    }

    /**
     * Count syllables in a word (used by BasicDocument in some templates).
     * We keep this here for completeness; EfficientDocument uses a no-regex helper.
     */
    protected int countSyllables(String word) {
        int count = 0;
        boolean newSyllable = true;
        String vowels = "aeiouy";
        char[] cArray = word.toLowerCase().toCharArray();

        for (int i = 0; i < cArray.length; i++) {
            if (vowels.indexOf(cArray[i]) >= 0) {
                if (newSyllable) {
                    count++;
                    newSyllable = false;
                }
            } else {
                newSyllable = true;
            }
        }
        if (word.toLowerCase().endsWith("e") && count > 1) count--;
        return count == 0 ? 1 : count;
    }

    /** Abstract methods to be implemented by subclasses */
    public abstract int getNumWords();
    public abstract int getNumSentences();
    public abstract int getNumSyllables();

    /** Return the Flesch readability score. */
    public double getFleschScore() {
        double words = Math.max(1, getNumWords());
        double sentences = Math.max(1, getNumSentences());
        double syllables = Math.max(1, getNumSyllables());
        return 206.835 - 1.015 * (words / sentences) - 84.6 * (syllables / words);
    }

    public String getText() {
        return this.text;
    }

    /** Simple test helper similar to Coursera templates. */
    public static boolean testCase(Document doc, int syllables, int words, int sentences) {
        System.out.println("Testing text: " + doc.getText());
        boolean passed = true;
        int syllFound = doc.getNumSyllables();
        int wordsFound = doc.getNumWords();
        int sentFound = doc.getNumSentences();

        if (syllFound != syllables) {
            System.out.println("Incorrect number of syllables. Found " + syllFound + ", expected " + syllables);
            passed = false;
        }
        if (wordsFound != words) {
            System.out.println("Incorrect number of words. Found " + wordsFound + ", expected " + words);
            passed = false;
        }
        if (sentFound != sentences) {
            System.out.println("Incorrect number of sentences. Found " + sentFound + ", expected " + sentences);
            passed = false;
        }

        if (passed) System.out.println("Test passed.\n");
        else System.out.println("Test failed.\n");

        return passed;
    }
}
