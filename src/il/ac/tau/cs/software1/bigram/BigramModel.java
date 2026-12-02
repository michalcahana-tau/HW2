package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary; // all the words
    int[][] mBigramCounts; // frequency matrix

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     * - a token with at least one English letter -> the token in lowercase
     * - a token made only of digits (an integer) -> SOME_NUM
     * - anything else is not a legal word -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * 
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */

    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] vocab = new String[MAX_VOCABULARY_SIZE];
        File file = new File(fileName);
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        int index = 0;
        while ((line = reader.readLine()) != null) {
            String[] linearray = line.split("\\s+");
            for (int i = 0; i < linearray.length; i++) {
                String token = BigramModel.normalizeWord(linearray[i].trim());
                if (token != null && index < MAX_VOCABULARY_SIZE && BigramModel.findIndex(vocab, token) == -1 ) {
                    vocab[index] = token;
                    index++;
                }
            }
        }
        String[] shortcopy = Arrays.copyOf(vocab, index);
        reader.close();
        return shortcopy;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCsounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        // Q2
        File file = new File(fileName);
        BufferedReader reader = new BufferedReader(new FileReader(file));
        int n = vocabulary.length;
        int[][] counts = new int[n][n];
        String line;
        while ((line = reader.readLine()) != null) {
            String[] linearray = line.split("\\s+");
            for (int i = 0; i < linearray.length; i++) {
                String token = BigramModel.normalizeWord(linearray[i].trim());
                int tokenindex = BigramModel.findIndex(vocabulary, token);
                if (tokenindex != -1 && i + 1 < linearray.length) {
                    String nexttoken = BigramModel.normalizeWord(linearray[i + 1].trim());
                    int nextindex = BigramModel.findIndex(vocabulary, nexttoken); // find index
                    if (nextindex != -1) { // covers next is: vocab word, same word
                        counts[tokenindex][nextindex]++;
                    }
                }
            }
        }
        reader.close();
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        // String baseName = fileName; // select filename

        // Vocab:
        String path = fileName + VOC_FILE_SUFFIX;
        BufferedWriter writer = new BufferedWriter(new FileWriter(new File(path)));
        String[] voc = mVocabulary;
        String wordscontent = "%d words".formatted(voc.length);
        writer.write(wordscontent);
        writer.newLine();
        for (int i = 0; i < voc.length; i++) {
            String icontent = "%d,%s".formatted(i, voc[i]);
            writer.write(icontent);
            writer.newLine();
        }
        writer.close();

        // Counts:
        path = fileName + COUNTS_FILE_SUFFIX;
        BufferedWriter countswriter = new BufferedWriter(new FileWriter(new File(path)));
        int[][] counts = mBigramCounts;
        for (int i = 0; i < counts.length; i++) {
            for (int j = 0; j < counts.length; j++) {
                if (counts[i][j] > 0) {
                    String icontent = "%d,%d:%d".formatted(i, j, counts[i][j]);
                    countswriter.write(icontent);
                    countswriter.newLine();
                }
            }
        }
        countswriter.close();

    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        String vocpath = fileName + VOC_FILE_SUFFIX;
        // voc
        File file = new File(vocpath);
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        line = reader.readLine();
        String[] linearray = line.split("\\s+");
        int numwords = Integer.parseInt(linearray[0]);
        String[] vocab = new String[numwords];
        while ((line = reader.readLine()) != null) {
            linearray = line.split(",", 2); // split by first comma
            int index = Integer.parseInt(linearray[0]);
            vocab[index] = linearray[1];

        }
        // mVocabulary = vocab;
        // System.err.println(Arrays.toString(vocab));
        mVocabulary = vocab;
        reader.close();

        String countspath = fileName + COUNTS_FILE_SUFFIX;
        file = new File(countspath);
        reader = new BufferedReader(new FileReader(file));
        int[][] counts = new int[numwords][numwords]; // init zeroes
        while ((line = reader.readLine()) != null) {
            linearray = line.split("[,:]");
            counts[Integer.parseInt(linearray[0])][Integer.parseInt(linearray[1])] = Integer.parseInt(linearray[2]);

        }
        // System.err.println(Arrays.deepToString(counts));
        mBigramCounts = counts;
        reader.close();
    }

    /*
     * @pre: sentence is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: each two words in the sentence are separated with a single space
     * 
     * @post: if sentence is probable, according to the model, $ret = true, else,
     * $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.isEmpty()){
            return true;
        }
        String[] senArray = sentence.split("\\s+");
        if (senArray.length == 1){
            if (getWordIndex(senArray[0]) != -1 ){return true;}
            else {return false;}
        }
        // word pairs:
        for (int i = 0; i < senArray.length -1 ; i++) {
        int paircount = getBigramCount(senArray[i],senArray[i+1]);
        if (paircount == 0){return false; }
        }         
        return true;

    }

    ////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    /////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of
     * word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words
     * does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the word with the lowest vocabulary index that appears most
     * frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * 
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise
     * calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = w implies that w is the word with the largest
     * cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
