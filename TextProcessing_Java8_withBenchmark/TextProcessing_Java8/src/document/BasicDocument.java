package document;

import java.util.List;

/**
 * BasicDocument: a straightforward (less efficient) implementation that
 * recomputes counts on each getter using tokenization and regex.
 * This is intentionally simpler/less optimized for benchmarking contrast.
 * Java 8 compatible.
 */
public class BasicDocument extends Document {

    public BasicDocument(String text) {
        super(text);
    }

    @Override
    public int getNumWords() {
        List<String> words = getTokens("[a-zA-Z]+");
        return words.size();
    }

    @Override
    public int getNumSentences() {
        // Any non-empty sequence of chars ending with no punctuation also counts as a sentence.
        List<String> sentences = getTokens("[^!?.]+");
        return sentences.size();
    }

    @Override
    public int getNumSyllables() {
        int count = 0;
        for (String word : getTokens("[a-zA-Z]+")) {
            count += countSyllables(word);
        }
        return count;
    }

    public static void main(String[] args) {
        BasicDocument d = new BasicDocument("This is a test. How many sentences are here?");
        System.out.println("Words: " + d.getNumWords());
        System.out.println("Sentences: " + d.getNumSentences());
        System.out.println("Syllables: " + d.getNumSyllables());
        System.out.printf("Flesch: %.2f%n", d.getFleschScore());
    }
}
