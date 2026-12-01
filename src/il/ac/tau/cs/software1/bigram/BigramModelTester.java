package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

/*
 * A small tester you can run locally (it is NOT graded, and it is NOT what GitHub Actions runs).
 * It prints an error code for every check that fails, and "done!" at the end.
 * Run it from the root of the repository, so that the relative paths below are found.
 * Feel free to add checks of your own.
 */
public class BigramModelTester {
    public static final String ALL_YOU_NEED_FILENAME = "resources/bigram/all_you_need.txt";
    public static final String ALL_YOU_NEED_MODEL_DIR = "resources/bigram/all_you_need_model";

    // Whole books (all of them are in the public domain). Add your own!
    // Moby Dick is the only one with more than MAX_VOCABULARY_SIZE different words;
    // its model needs about 1 GB of memory, so remove it from the list if you get
    // an OutOfMemoryError.
    public static final String[] BOOKS = {
            "resources/bigram/emma.txt",
            "resources/bigram/alice.txt",
            "resources/bigram/sense_and_sensibility.txt",
            "resources/bigram/the_man_who_was_thursday.txt",
            "resources/bigram/moby_dick.txt",
    };
    public static final String[] WORDS_TO_TRY = { "good", "he", "said", "man", "day" };
    
    //Main:xs
    public static void main(String[] args) throws IOException {
    // localTest();
    defaultTests();
    // edgeCaseTestsQ1();
    return;
    }
    // Default tests (originally in the file):
    public static void defaultTests() throws IOException {
        // Q1:
        BigramModel sG = new BigramModel();
        String[] voc = sG.buildVocabularyIndex(ALL_YOU_NEED_FILENAME);
        if (voc.length != 5) {
            System.out.println("Error 1.1");
        }
        if (!Arrays.equals(voc, new String[] { "love", "all", "you", "need", "is" })) {
            System.out.println("Error 1.2");
        }
        // Q2:
        int[][] counts = sG.buildCountsArray(ALL_YOU_NEED_FILENAME, voc);
        if (counts[0][0] != 3) { // count of "love love"
            System.out.println("Error 2.1");
        }
        if (counts[1][2] != 3) { // count of "all you"
            System.out.println("Error 2.2");
        }

        sG.initModel(ALL_YOU_NEED_FILENAME);
        sG.saveModel(ALL_YOU_NEED_MODEL_DIR);
        sG.loadModel(ALL_YOU_NEED_MODEL_DIR);

        if (!Arrays.equals(sG.mVocabulary, new String[] { "love", "all", "you", "need", "is" })) {
            System.out.println("Error 4.1");
        }
        if (sG.mBigramCounts[0][0] != 3) { // count of "love love"
            System.out.println("Error 4.2");
        }
        if (sG.mBigramCounts[1][2] != 3) { // count of "all you"
            System.out.println("Error 4.3");
        }

        // if (!sG.isLegalSentence("love is all")) {
        //     System.out.println("Error 5.1");
        // }
        // if (sG.isLegalSentence("love is is")) {
        //     System.out.println("Error 5.2");
        // }
        // if (sG.isLegalSentence("love the beatles")) {
        //     System.out.println("Error 5.3");
        // }

        // // The methods below are already implemented, but they rely on your model
        // if (sG.getWordIndex("love") != 0) {
        //     System.out.println("Error 6.1");
        // }
        // if (sG.getBigramCount("is", "love") != 2) {
        //     System.out.println("Error 6.2");
        // }
        // if (sG.getBigramCount("strawberry", "fields") != 0) {
        //     System.out.println("Error 6.3");
        // }
        // if (!"love".equals(sG.getMostFrequentProceeding("is"))) {
        //     System.out.println("Error 6.4");
        // }

        // Whole books: this may take a while.
        // For example, in Emma the closest word to "good" should be "great".
        // for (String book : BOOKS) {
        //     sG.initModel(book);
        //     System.out.println(book + ": " + sG.mVocabulary.length + " words in the vocabulary");
        //     for (String word : WORDS_TO_TRY) {
        //         if (sG.getWordIndex(word) != BigramModel.ELEMENT_NOT_FOUND) {
        //             System.out.println("    closest word to '" + word + "': " + sG.getClosestWord(word));
        //         }
        //     }
        // }
        System.err.println("Default Tests Done");

    }

    // Edge-case tests for Q1 (buildVocabularyIndex)..
    public static final String EDGE_DIR = "../scratch/bigram_tests/";
    public static void edgeCaseTestsQ1() throws IOException {
        System.out.println("=== Q1 edge cases ===");

        checkVoc("E1 illegal tokens", EDGE_DIR + "t1_illegal.txt",
                new String[] { "love", "hello" });
        checkVoc("E2 numbers", EDGE_DIR + "t2_numbers.txt",
                new String[] { "some_num", "hello", "world" });
        checkVoc("E3 case + punctuation", EDGE_DIR + "t3_case_punct.txt",
                new String[] { "man", "man's" });
        checkVoc("E4 tricky tokens", EDGE_DIR + "t4_tricky.txt",
                new String[] { "3rd", "some-thing" });
        checkVoc("E5 messy whitespace", EDGE_DIR + "t5_whitespace.txt",
                new String[] { "hello", "world", "again" });
        checkVoc("E6 empty file", EDGE_DIR + "t6_empty.txt",
                new String[] {});
        checkVoc("E7 only illegal", EDGE_DIR + "t7_only_illegal.txt",
                new String[] {});

        BigramModel sG = new BigramModel();

        // E9: order of first appearance (alice.txt starts with "CHAPTER I Down the Rabbit Hole")
        String[] alice = sG.buildVocabularyIndex("resources/bigram/alice.txt");
        if (alice.length < 3 || !alice[0].equals("chapter") || !alice[1].equals("i")
                || !alice[2].equals("down")) {
            System.out.println("Error E9 first-appearance order");
        }

        // E10: @post - the fields must not change
        sG.initModel(ALL_YOU_NEED_FILENAME);
        String[] before = sG.mVocabulary;
        sG.buildVocabularyIndex(EDGE_DIR + "t1_illegal.txt");
        if (sG.mVocabulary != before) { // == / != on arrays compares identity (same object?)
            System.out.println("Error E10 buildVocabularyIndex changed mVocabulary");
        }

        // E8: the limit (slow - Moby Dick is a big book, give it some time)
        System.out.println("E8 running on moby_dick.txt (may take a while)...");
        String[] moby = sG.buildVocabularyIndex("resources/bigram/moby_dick.txt");
        if (moby.length != BigramModel.MAX_VOCABULARY_SIZE) {
            System.out.println("Error E8 limit: expected length " + BigramModel.MAX_VOCABULARY_SIZE
                    + ", got " + moby.length);
        }

        System.out.println("=== Q1 edge cases done ===");
    }
    // Runs buildVocabularyIndex on one file and compares to the expected array.
    private static void checkVoc(String label, String path, String[] expected) throws IOException {
        if (!new File(path).exists()) {
            System.out.println("SKIPPED " + label + " (file not found: " + path + ")");
            return;
        }
        String[] got = new BigramModel().buildVocabularyIndex(path);
        if (!Arrays.equals(got, expected)) {
            System.out.println("Error " + label);
            System.out.println("    expected: " + Arrays.toString(expected));
            System.out.println("    got:      " + Arrays.toString(got));
        }
    }
    
    public static void localTest() throws IOException {
        System.err.println("Local Start: ");
        // Local Q1 from default
        BigramModel sG = new BigramModel();
        String[] voc = sG.buildVocabularyIndex(ALL_YOU_NEED_FILENAME);
        // if (voc.length != 5) {
        //     System.out.println("Error 1.1");
        // }
        // if (!Arrays.equals(voc, new String[] { "love", "all", "you", "need", "is" })) {
        //     System.out.println("Error 1.2");
        // }

        //Q2 Checks:
        String fileName = ALL_YOU_NEED_FILENAME;
        sG.initModel(ALL_YOU_NEED_FILENAME);
       

        // // Custom - checking a non vocab word:
        // System.err.println("Non vocab word check: ");
        // String [] custom_voc = {"love", "you"};
        // voc = custom_voc;
        // System.err.println(Arrays.toString(voc));
        // int[][] resultcounts = sG.buildCountsArray(fileName,voc);
        // System.err.println(Arrays.deepToString(resultcounts));

        // // Custom - with numbers 
        // System.err.println("Numbers Check: ");
        // String path = makeTempFile("love all 41412 you\nlove 541124 you");
        // voc = sG.buildVocabularyIndex(path);
        // int[][] counts = sG.buildCountsArray(path, voc);
        // System.err.println(Arrays.toString(voc));
        // System.err.println(Arrays.deepToString(counts));

        // //Check on empty text: 
        // System.err.println("Empty text check: ");
        // path = makeTempFile("");
        // voc = sG.buildVocabularyIndex(path);
        // counts = sG.buildCountsArray(path, voc);
        // System.err.println(Arrays.toString(voc));
        // System.err.println(Arrays.deepToString(counts));
        //

        //Q3: test in scratch file - outside repo
    
        sG.saveModel("../scratch/test_model");
        sG.loadModel(ALL_YOU_NEED_MODEL_DIR);
        System.out.println("Local Done");
    }

    // private static String makeTempFile(String content) throws IOException {
    //     File temp = File.createTempFile("bigram_test_", ".txt");
    //     temp.deleteOnExit(); // automatically cleaned up when the program finishes
    //     BufferedWriter writer = new BufferedWriter(new FileWriter(temp));
    //     writer.write(content);
    //     writer.close();
    //     return temp.getAbsolutePath();
    // }

}
