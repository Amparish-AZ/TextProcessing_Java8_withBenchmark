package document;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Benchmark both BasicDocument and EfficientDocument by timing construction
 * + single call to getFleschScore() for increasing amounts of text.
 *
 * Java 8 compatible.
 */
public class DocumentBenchmarking {

    // You can tweak these for your environment
    private static final int TRIALS = 20;        // average over N trials for smoother numbers
    private static final int START = 5000;       // start with 5k chars
    private static final int INCREMENT = 5000;   // add 5k chars each step
    private static final int NUM_STEPS = 10;     // total steps
    // Change this path if you want to use a larger file
    private static final String FILENAME = "data/sample.txt";

    public static void main(String[] args) {
        System.out.println("NumberOfChars\tBasicTime(ms)\tEfficientTime(ms)");

        for (int step = 0; step < NUM_STEPS; step++) {
            int numToRead = START + step * INCREMENT;
            String text = getStringFromFile(FILENAME, numToRead);

            // Warmup (JIT) - optional small warmup to stabilize timings
            // new BasicDocument(text).getFleschScore();
            // new EfficientDocument(text).getFleschScore();

            // -------- Time BasicDocument --------
            long basicStart = System.nanoTime();
            for (int i = 0; i < TRIALS; i++) {
                Document d = new BasicDocument(text);
                d.getFleschScore();
            }
            long basicEnd = System.nanoTime();
            double basicMs = (basicEnd - basicStart) / 1_000_000.0 / TRIALS;

            // -------- Time EfficientDocument --------
            long efficStart = System.nanoTime();
            for (int i = 0; i < TRIALS; i++) {
                Document d = new EfficientDocument(text);
                d.getFleschScore();
            }
            long efficEnd = System.nanoTime();
            double efficientMs = (efficEnd - efficStart) / 1_000_000.0 / TRIALS;

            System.out.println(numToRead + "\t" + String.format("%.4f", basicMs) + "\t" +
                               String.format("%.4f", efficientMs));
        }
    }

    /**
     * Read up to numChars characters from file and return as a String.
     * If file is shorter than numChars, returns the entire file.
     */
    public static String getStringFromFile(String filename, int numChars) {
        StringBuilder sb = new StringBuilder(numChars);
        try (FileInputStream inputFile = new FileInputStream(filename);
             InputStreamReader streamReader = new InputStreamReader(inputFile);
             BufferedReader reader = new BufferedReader(streamReader)) {

            int val;
            int count = 0;
            while ((val = reader.read()) != -1 && count < numChars) {
                sb.append((char) val);
                count++;
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + filename + " -> " + e.getMessage());
        }
        return sb.toString();
    }
}
