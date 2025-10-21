package document;

import java.util.List;

/**
 * EfficientDocument: caches word, sentence, and syllable counts
 * using a single pass through the text.
 * Java 8 compatible.
 */
public class EfficientDocument extends Document {

    // Cached counts
    private int numWords;
    private int numSentences;
    private int numSyllables;

    /** Constructor */
    public EfficientDocument(String text) {
        super(text);
        processText(); // compute once
    }

    /**
     * Make one pass through tokens list and store counts.
     * Tokens come from pattern: [!?.]+|[a-zA-Z]+
     */
    private void processText() {
        List<String> tokens = getTokens("[!?.]+|[a-zA-Z]+");

        int words = 0, sentences = 0, syllables = 0;
        boolean lastWasWord = false;

        for (String tok : tokens) {
            if (isWord(tok)) {
                words++;
                syllables += countSyllablesNoRegex(tok);
                lastWasWord = true;
            } else {
                sentences++;         // punctuation token ends a sentence
                lastWasWord = false;
            }
        }
        // If the final token was a word (no terminal punctuation), count a sentence
        if (lastWasWord && words > 0) {
            sentences++;
        }

        this.numWords = words;
        this.numSentences = sentences;
        this.numSyllables = syllables;
    }

    // =================== Helpers (no per-token regex) ===================

    /** A token is a word if it consists only of letters. */
    private boolean isWord(String token) {
        if (token == null || token.isEmpty()) return false;
        for (int i = 0; i < token.length(); i++) {
            if (!Character.isLetter(token.charAt(i))) return false;
        }
        return true;
    }

    private boolean isVowel(char c) {
        switch (Character.toLowerCase(c)) {
            case 'a': case 'e': case 'i': case 'o': case 'u': case 'y':
                return true;
            default:
                return false;
        }
    }

    /**
     * Count syllables without regex.
     * - contiguous vowels count as 1 syllable
     * - trailing 'e' does not count if there's another syllable
     * - at least 1 syllable per word
     */
    private int countSyllablesNoRegex(String word) {
        String w = word.toLowerCase();
        int count = 0;
        boolean inVowelRun = false;

        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if (isVowel(c)) {
                if (!inVowelRun) {
                    count++;
                    inVowelRun = true;
                }
            } else {
                inVowelRun = false;
            }
        }

        // handle silent trailing 'e'
        if (w.endsWith("e") && count > 1) {
            int before = w.length() - 2;
            if (before >= 0 && !isVowel(w.charAt(before))) {
                count--;
            }
        }
        return Math.max(1, count);
    }

    // =================== Required getters (cached) ===================

    @Override
    public int getNumWords() { return numWords; }

    @Override
    public int getNumSentences() { return numSentences; }

    @Override
    public int getNumSyllables() { return numSyllables; }

    // =================== Demo & simple tests ===================
    public static void main(String[] args) {
        EfficientDocument doc = new EfficientDocument(
            "Hello world! This is a test. How many sentences are here?"
        );
        System.out.println(doc);
        System.out.printf("Flesch Score: %.2f%n", doc.getFleschScore());

        // Quick built-in tests via Document.testCase
        Document.testCase(new EfficientDocument("This is a test.  How many???  " +
                "Senteeeeeences are here... there should be 3!"), 16, 13, 3);
        Document.testCase(new EfficientDocument("Segue"), 2, 1, 1);
        Document.testCase(new EfficientDocument("Sentence, with, commas!"), 6, 3, 1);
        Document.testCase(new EfficientDocument("many???  Senteeeeeences are"), 8, 3, 2);
    }

    @Override
    public String toString() {
        return "EfficientDocument [words=" + numWords +
               ", sentences=" + numSentences +
               ", syllables=" + numSyllables + "]";
    }
}
