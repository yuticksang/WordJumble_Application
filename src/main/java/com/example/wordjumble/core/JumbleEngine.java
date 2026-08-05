package com.example.wordjumble.core;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class JumbleEngine {

        // for fast lookup
        private static Map<Integer, List<String>> wordsByLength = null;
        private static List<String> allWords = null;
        private static final Object LOCK = new Object();

        // initialize cache that call once only
        private void initializeWordCache() {
            if (wordsByLength != null) return;

            synchronized (LOCK) {
                if (wordsByLength != null) return;

                Map<Integer, List<String>> tempWordsByLength = new HashMap<>();
                List<String> tempAllWords = new ArrayList<>();

                
                try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("words.txt");
                    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

                    if (inputStream == null){
                        throw new FileNotFoundException("Resource file 'words.txt' not found in classpath.");
                    }

                    String line;
                    while ((line = reader.readLine()) != null) {
                        String word = line.trim().toLowerCase();

                        if (word.isEmpty()) continue;
                        

                        tempAllWords.add(word);
                        tempWordsByLength.computeIfAbsent(word.length(), k -> new ArrayList<>()).add(word);
                        // use computeIfAbsent that auto create new list if the key not exist
                    }
                    
                } catch (IOException e) {
                    throw new RuntimeException("Error reading words.txt", e);
                }

                allWords = Collections.unmodifiableList(tempAllWords);
                wordsByLength = tempWordsByLength.entrySet().stream()
                        .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> Collections.unmodifiableList(e.getValue())
                        ));

            }

        }

        private void generateCombinations(String sourceWord, String currentCombination, 
                                 int minLength, java.util.Set<String> result, 
                                 Map<Character, Integer> remainingChars) {
    
                
                if (currentCombination.length() >= minLength) {
                    if (allWords.contains(currentCombination)) {
                        result.add(currentCombination);
                    }
                }
                
                // If reached maximum possible length then stop
                if (currentCombination.length() >= sourceWord.length()) {
                    return;
                }
                
               
            for (Map.Entry<Character, Integer> entry : remainingChars.entrySet()) {
                char ch = entry.getKey();
                int count = entry.getValue();
                
                if (count > 0) {
                    
                    remainingChars.put(ch, count - 1);

                    // Recurse with updated character counts
                    generateCombinations(sourceWord, currentCombination + ch,
                            minLength, result, remainingChars);

                    // Backtrack - restore character count
                    remainingChars.put(ch, count);
                }
            }
        }


    /**
     * From the input `word`, produces/generates a copy which has the same
     * letters, but in different ordering.
     *
     * Example: from "elephant" to "lehnaetp".
     *
     * Evaluation/Grading:
     * a) pass unit test: JumbleEngineTest#scramble()
     * b) scrambled letters/output must not be the same as input
     *
     * @param word  The input word to scramble the letters.
     * @return  The scrambled output/letters.
     */
    public String scramble(String word) {
       
        if (word == null || word.length() <= 1){
            return word;
        }

        char[] chars = word.toCharArray();
        Random random = new Random();

        for (int i = chars.length - 1; i > 0; i--){
            int j = random.nextInt(i + 1);

            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        String scrambledResult = new String(chars);

        //check the scrambled result still same with the original word
        int retries = 0;
        while (scrambledResult.equals(word) && retries < 10){
            for (int i = chars.length - 1; i > 0; i--){
                int j = random.nextInt(i + 1);

                char temp = chars[i];
                chars[i] = chars[j];
                chars[j] = temp;
            }
            scrambledResult = new String(chars);
            retries++;
        }
        return scrambledResult;
    }

    /**
     * Retrieves the palindrome words from the internal
     * word list/dictionary ("src/main/resources/words.txt").
     *
     * Word of single letter is not considered as valid palindrome word.
     *
     * Examples: "eye", "deed", "level".
     *
     * Evaluation/Grading:
     * a) able to access/use resource from classpath
     * b) using inbuilt Collections
     * c) using "try-with-resources" functionality/statement
     * d) pass unit test: JumbleEngineTest#palindrome()
     *
     * @return  The list of palindrome words found in system/engine.
     * @see https://www.google.com/search?q=palindrome+meaning
     */
    public Collection<String> retrievePalindromeWords() {
        /*
         * Refer to the method's Javadoc (above) and implement accordingly.
         * Must pass the corresponding unit tests.
         */
        List<String> palindromes = new ArrayList<>();

        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("words.txt");
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            if (inputStream == null){
                throw new FileNotFoundException("Resource file 'words.txt' not found in classpath.");
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim();

                if (word.length() <= 1){
                    continue;
                }

                if (isPalindrome(word)){
                    palindromes.add(word);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading words.txt", e);
        }

        Collections.sort(palindromes);
        return palindromes;

    }

    private boolean isPalindrome(String word){
    
        if (word == null || word.length() <= 1) {
            return false;  
        }
        
        // Convert to lowercase for case-insensitive 
        word = word.toLowerCase();
        
        int left = 0;
        int right = word.length() - 1;

        while (left < right){
            if (word.charAt(left) != word.charAt(right)){
                return false;
            }
            left++;
            right--;
        }
        return true;
    }
    
    /**
     * Picks one word randomly from internal word list.
     *
     * Evaluation/Grading:
     * a) pass unit test: JumbleEngineTest#randomWord()
     * b) provide a good enough implementation, if not able to provide a fast lookup
     * c) bonus points, if able to implement a fast lookup/scheme
     *
     * @param length  The word picked, must of length.
     *                When length is null, then return random word of any length.
     * @return  One of the word (randomly) from word list.
     *          Or null if none matching.
    */

    public String pickOneRandomWord(Integer length) {
       
       
        initializeWordCache();

        List<String> candidateWords;
        if (length != null) {
                candidateWords = wordsByLength.get(length);
        } else {
                candidateWords = allWords;
        }

        if (candidateWords == null || candidateWords.isEmpty()) {
                return null;
        }

        Random random = new Random();
        int randomIndex = random.nextInt(candidateWords.size());
        return candidateWords.get(randomIndex);
    
    }

    

    /**
     * Checks if the `word` exists in internal word list.
     * Matching is case insensitive.
     *
     * Evaluation/Grading:
     * a) pass related unit tests in "JumbleEngineTest"
     * b) provide a good enough implementation, if not able to provide a fast lookup
     * c) bonus points, if able to implement a fast lookup/scheme
     *
     * @param word  The input word to check.
     * @return  true if `word` exists in internal word list.
     */
    public boolean exists(String word) {
        
        if (word == null || word.trim().isEmpty()){
            return false;
        }

        initializeWordCache();

        String lowerCaseWord = word.trim().toLowerCase();

        return allWords.contains(lowerCaseWord);
    }

    /**
     * Finds all the words from internal word list which begins with the
     * input `prefix`.
     * Matching is case insensitive.
     *
     * Invalid `prefix` (null, empty string, blank string, non letter) will
     * return empty list.
     *
     * Evaluation/Grading:
     * a) pass related unit tests in "JumbleEngineTest"
     * b) provide a good enough implementation, if not able to provide a fast lookup
     * c) bonus points, if able to implement a fast lookup/scheme
     *
     * @param prefix  The prefix to match.
     * @return  The list of words matching the prefix.
     */
    public Collection<String> wordsMatchingPrefix(String prefix) {
   
        List<String> matchingWords = new ArrayList<>();

        if (prefix == null || prefix.trim().isEmpty()){
            return matchingWords;
        }

        String trimmedPrefix = prefix.trim().toLowerCase();

       
        if (!trimmedPrefix.matches("[a-zA-Z]+")) {
            return matchingWords; 
        }

        initializeWordCache();

        for (String word : allWords) {
            if (word.startsWith(trimmedPrefix)) {
                matchingWords.add(word);
            }
        }

        Collections.sort(matchingWords);
        return matchingWords;
    }

    /**
     * Finds all the words from internal word list that is matching
     * the searching criteria.
     *
     * `startChar` and `endChar` must be 'a' to 'z' only. And case insensitive.
     * `length`, if have value, must be positive integer (>= 1).
     *
     * Words are filtered using `startChar` and `endChar` first.
     * Then apply `length` on the result, to produce the final output.
     *
     * Must have at least one valid value out of 3 inputs
     * (`startChar`, `endChar`, `length`) to proceed with searching.
     * Otherwise, return empty list.
     *
     * Evaluation/Grading:
     * a) pass related unit tests in "JumbleEngineTest"
     * b) provide a good enough implementation, if not able to provide a fast lookup
     * c) bonus points, if able to implement a fast lookup/scheme
     *
     * @param startChar  The first character of the word to search for.
     * @param endChar    The last character of the word to match with.
     * @param length     The length of the word to match.
     * @return  The list of words matching the searching criteria.
     */
    public Collection<String> searchWords(Character startChar, Character endChar, Integer length) {
       
        List<String> matchingWords = new ArrayList<>();

        if (startChar == null && endChar == null && length == null){
            return matchingWords;
        }

        Character normalizedStartChar = null;
        Character normalizedEndChar = null;

        if (startChar != null){
            normalizedStartChar = Character.toLowerCase(startChar);

            if (normalizedStartChar < 'a' || normalizedStartChar > 'z') {
                return matchingWords;
            }

        }

        if (endChar != null){
            normalizedEndChar = Character.toLowerCase(endChar);

            if (normalizedEndChar < 'a' || normalizedEndChar > 'z') {
                return matchingWords;
            }

        }

        if (length != null && length < 1){
            return matchingWords;
        }
        
        initializeWordCache();

        List<String> candidateWords;

        if (length != null) {
            candidateWords = wordsByLength.get(length);
            if(candidateWords == null){
                return matchingWords;
            }
    
        }else {
            candidateWords = allWords;
        }

        for (String word: candidateWords){

            boolean matches = true;

            if (normalizedStartChar != null){
                if(word.isEmpty() || word.charAt(0) != normalizedStartChar){
                    matches = false;
                }
            } 

            if (normalizedEndChar != null){
                if(word.isEmpty() || word.charAt(word.length() - 1) != normalizedEndChar){
                    matches = false;
                }
            } 

            if (matches) {
                matchingWords.add(word);
            }
        }

        Collections.sort(matchingWords);
        return matchingWords;
    }

    /**
     * Generates all possible combinations of smaller/sub words using the
     * letters from input word.
     *

      
        

    }

    /**
     * Generates all possible combinations of smaller/sub words using the
     * letters from input word.
     *
     * The `minLength` set the minimum length of sub word that is considered
     * as acceptable word.
     *
     * If length of input `word` is less than `minLength`, then return empty list.
     *
     * The sub words must exist in internal word list.
     *
     * Example: From "yellow" and `minLength` = 3, the output sub words:
     *     low, lowly, lye, ole, owe, owl, well, welly, woe, yell, yeow, yew, yowl
     *
     * Evaluation/Grading:
     * a) pass related unit tests in "JumbleEngineTest"
     * b) provide a good enough implementation, if not able to provide a fast lookup
     * c) bonus points, if able to implement a fast lookup/scheme
     *
     * @param word       The input word to use as base/seed.
     * @param minLength  The minimum length (inclusive) of sub words.
     *                   Expects positive integer.
     *                   Default is 3.
     * @return  The list of sub words constructed from input `word`.
     */
    public Collection<String> generateSubWords(String word, Integer minLength) {
        
        List<String> subWords = new ArrayList<>();

        if (word == null || word.length() == 0) {
            return subWords;
        }

        if (minLength == null) {
            minLength = 3;
        }else if (minLength <= 0) {
            return subWords;
        }

        String normalizedWord = word.trim().toLowerCase();
    
        // If input word is shorter than minLength, return empty list
        if (normalizedWord.length() < minLength) {
            return subWords;
        }

        if (minLength.equals(normalizedWord.length())) {
            return subWords;
        }

        initializeWordCache();

        // Count character frequencies
        Map<Character, Integer> charCount = new HashMap<>();
        for (char c : normalizedWord.toCharArray()) {
            charCount.put(c, charCount.getOrDefault(c, 0) + 1);
        }

        // avoid duplicates during generation
        java.util.Set<String> uniqueSubWords = new java.util.HashSet<>();

        // Use the fixed generateCombinations method
        generateCombinations(normalizedWord, "", minLength, uniqueSubWords, charCount);

        uniqueSubWords.remove(normalizedWord);

        subWords.addAll(uniqueSubWords);
        Collections.sort(subWords);

        return subWords;

    }





    /**
     * Creates a game state with word to guess, scrambled letters, and
     * possible combinations of words.
     *
     * Word is of length 6 characters.
     * The minimum length of sub words is of length 3 characters.
     *
     * @param length     The length of selected word.
     *                   Expects >= 3.
     * @param minLength  The minimum length (inclusive) of sub words.
     *                   Expects positive integer.
     *                   Default is 3.
     * @return  The game state.
     */
    public GameState createGameState(Integer length, Integer minLength) {
        Objects.requireNonNull(length, "length must not be null");
        if (minLength == null) {
            minLength = 3;
        } else if (minLength <= 0) {
            throw new IllegalArgumentException("Invalid minLength=[" + minLength + "], expect positive integer");
        }
        if (length < 3) {
            throw new IllegalArgumentException("Invalid length=[" + length + "], expect greater than or equals 3");
        }
        if (minLength > length) {
            throw new IllegalArgumentException("Expect minLength=[" + minLength + "] greater than length=[" + length + "]");
        }
        String original = this.pickOneRandomWord(length);
        if (original == null) {
            throw new IllegalArgumentException("Cannot find valid word to create game state");
        }
        String scramble = this.scramble(original);
        Map<String, Boolean> subWords = new TreeMap<>();
        for (String subWord : this.generateSubWords(original, minLength)) {
            subWords.put(subWord, Boolean.FALSE);
        }
        return new GameState(original, scramble, subWords);
    }

}
