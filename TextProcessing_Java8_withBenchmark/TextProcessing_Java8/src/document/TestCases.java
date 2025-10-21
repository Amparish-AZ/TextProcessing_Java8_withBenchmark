package document;

public class TestCases {
    public static void main(String[] args) {
        Document.testCase(new EfficientDocument("This is a test."), 2, 4, 1);
        Document.testCase(new EfficientDocument("Hello world! This is a test. How many sentences are here?"),
                12, 10, 3);
        Document.testCase(new EfficientDocument("One two three four five six seven eight nine ten"),
                10, 10, 1);
    }
}
