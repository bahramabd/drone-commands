package com.dronecommands.pipeline;

import java.util.*;

public class WordToNumberConverter {

    private static final Map<String, Integer> numberMap = new HashMap<>();
    static {
        numberMap.put("zero", 0);
        numberMap.put("one", 1);
        numberMap.put("two", 2);
        numberMap.put("three", 3);
        numberMap.put("four", 4);
        numberMap.put("five", 5);
        numberMap.put("six", 6);
        numberMap.put("seven", 7);
        numberMap.put("eight", 8);
        numberMap.put("nine", 9);
        numberMap.put("ten", 10);
        numberMap.put("eleven", 11);
        numberMap.put("twelve", 12);
        numberMap.put("thirteen", 13);
        numberMap.put("fourteen", 14);
        numberMap.put("fifteen", 15);
        numberMap.put("sixteen", 16);
        numberMap.put("seventeen", 17);
        numberMap.put("eighteen", 18);
        numberMap.put("nineteen", 19);
        numberMap.put("twenty", 20);
        numberMap.put("thirty", 30);
        numberMap.put("forty", 40);
        numberMap.put("fifty", 50);
        numberMap.put("sixty", 60);
        numberMap.put("seventy", 70);
        numberMap.put("eighty", 80);
        numberMap.put("ninety", 90);
        numberMap.put("hundred", 100);
        numberMap.put("thousand", 1000);
    }

    public static String convertNumberWordsInText(String input) {
        String[] tokens = input.toLowerCase().split("\\s+");
        StringBuilder result = new StringBuilder();

        List<String> numberBuffer = new ArrayList<>();

        for (int i = 0; i < tokens.length; i++) {
            String word = tokens[i];

            if (numberMap.containsKey(word)) {
                // Add to buffer if word is a number word
                numberBuffer.add(word);
            } else {
                // When we hit a non-number word, convert buffered number words if any
                if (!numberBuffer.isEmpty()) {
                    int number = convertNumberWords(numberBuffer);
                    result.append(number).append(" ");
                    numberBuffer.clear();
                }
                // Append the non-number word
                result.append(word).append(" ");
            }
        }

        // If buffer remains at end, convert it
        if (!numberBuffer.isEmpty()) {
            int number = convertNumberWords(numberBuffer);
            result.append(number).append(" ");
        }

        return result.toString().trim();
    }

    private static int convertNumberWords(List<String> words) {
        int total = 0;
        int current = 0;

        for (String word : words) {
            int value = numberMap.get(word);

            if (value == 100) { // hundred
                if (current == 0) current = 1;
                current *= 100;
            } else if (value == 1000) { // thousand
                if (current == 0) current = 1;
                total += current * 1000;
                current = 0;
            } else {
                current += value;
            }
        }
        total += current;
        return total;
    }
}