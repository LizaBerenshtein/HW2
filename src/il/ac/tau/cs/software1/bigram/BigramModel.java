package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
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

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        // TODO: implement
        File file = new File(fileName);
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();
        String[] file_vocab = new String[MAX_VOCABULARY_SIZE];
        int wordCount = 0;

        while (line != null && wordCount < MAX_VOCABULARY_SIZE){
            String[] line_arg= line.trim().split("\\s+");

            for( int i=0 ; i < line_arg.length && wordCount < MAX_VOCABULARY_SIZE ; i++){
                String norm_word = normalizeWord(line_arg[i]);
                if( norm_word != null ){
                    if (findIndex(file_vocab, norm_word) == ELEMENT_NOT_FOUND){
                    file_vocab[wordCount] = norm_word;
                    wordCount += 1;
                    }
                }
            }
            line = reader.readLine();
        }
        String[] res_vocab = new String[wordCount];
        for( int j=0 ; j < wordCount ; j++){
            res_vocab[j]= file_vocab[j];
        }
        reader.close();
        return res_vocab;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        // TODO: implement
        File file = new File(fileName);
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();
        int[][] counts = new int[vocabulary.length][vocabulary.length];

        while (line != null){
            String[] line_arg= line.trim().split("\\s+");

            for( int i=0 ; i < (line_arg.length -1) ; i++){
                String norm_word = normalizeWord(line_arg[i]);
                if( norm_word != null ){
                    String next_word = normalizeWord(line_arg[i+1]);
                    if( next_word != null){
                        int x = findIndex(vocabulary, norm_word);
                        int y = findIndex(vocabulary, next_word);
                        if ( x != ELEMENT_NOT_FOUND && y != ELEMENT_NOT_FOUND){
                            counts[x][y] += 1;
                        }
                    }
                }
            }
            line = reader.readLine();
        }
        reader.close();
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        // TODO: implement
        File file_voc = new File(fileName + VOC_FILE_SUFFIX);
        File file_counts = new File(fileName + COUNTS_FILE_SUFFIX);
        BufferedWriter writer_voc = new BufferedWriter(new FileWriter(file_voc));
        BufferedWriter writer_counts = new BufferedWriter(new FileWriter(file_counts));
        writer_voc.write(mVocabulary.length + " words");
        writer_voc.newLine();

        for ( int i=0 ; i < mVocabulary.length ; i++){
            writer_voc.write( i + "," + mVocabulary[i]);
            writer_voc.newLine();
        }
        writer_voc.close();

        for ( int i=0 ; i < mBigramCounts.length ; i++){
            for( int j=0 ; j < mBigramCounts[i].length ; j++ ){
                if (mBigramCounts[i][j] != 0){
                    writer_counts.write(i+ "," + j + ":" + mBigramCounts[i][j]);
                    writer_counts.newLine();
                }
            }
        }
        writer_counts.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        // TODO: implement
        File file_voc = new File(fileName + VOC_FILE_SUFFIX);
        BufferedReader reader_voc = new BufferedReader(new FileReader(file_voc));
        File file_counts = new File(fileName + COUNTS_FILE_SUFFIX);
        BufferedReader reader_counts = new BufferedReader(new FileReader(file_counts));

        String line = reader_voc.readLine();
        String[] parts = line.split(" ");
        int size = Integer.parseInt(parts[0]);
        String[] vocabulary = new String[size];
        int[][] counts = new int[size][size];
        line = reader_voc.readLine();

        for( int i=0 ; i < size ; i++){
            String[] word_parts = line.split(",", 2);
            int index = Integer.parseInt(word_parts[0]);
            String word = word_parts[1];
            vocabulary[index]= word;
            line = reader_voc.readLine();
        }
        reader_voc.close();

        String line2 = reader_counts.readLine();
        while (line2 != null) {
            String[] index_parts = line2.split("[,:]");
            int i = Integer.parseInt(index_parts[0]);
            int j = Integer.parseInt(index_parts[1]);
            int count = Integer.parseInt(index_parts[2]);
            counts[i][j]= count;
            line2 = reader_counts.readLine();
        }
        reader_counts.close();

        mVocabulary = vocabulary;
        mBigramCounts = counts;
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        // TODO: implement
        String[] words = sentence.split(" ");

        if (sentence.isEmpty()) {
            return true;
        }

        if (words.length == 1) {
            if (findIndex(mVocabulary, words[0]) != ELEMENT_NOT_FOUND){
                return true;
            }
            return false;
        }

        for( int i=0 ; i < (words.length -1) ; i++){
            int x = findIndex(mVocabulary, words[i]);
            int y = findIndex(mVocabulary, words[i+1]);
            if (x == ELEMENT_NOT_FOUND || y == ELEMENT_NOT_FOUND) {
                return false;
            }
            if(mBigramCounts[x][y] == 0){
                return false;
            }
        }

        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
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
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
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
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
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
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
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
