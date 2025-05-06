package com.dronecommands.pipeline;

import android.content.Context;
import android.util.Log;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Predict {
    private static JSONObject COMMANDS;
    private static JSONObject POSITIONS;
    private Context context;

    // Constructor accepting the context to access assets
    public Predict(Context context) {
        this.context = context;
        loadCommandsAndPositions();
    }

    /**
     * Load commands and positions from assets
     */
    private void loadCommandsAndPositions() {
        try {
            // Load commands.json from assets
            InputStream commandsInputStream = context.getAssets().open("config/commands.json");
            InputStreamReader commandsReader = new InputStreamReader(commandsInputStream);
            COMMANDS = (JSONObject) new JSONParser().parse(commandsReader);

            // Load positions.json from assets
            InputStream positionsInputStream = context.getAssets().open("config/positions.json");
            InputStreamReader positionsReader = new InputStreamReader(positionsInputStream);
            POSITIONS = (JSONObject) new JSONParser().parse(positionsReader);
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
    }

    /**
     * Find the best matching phrase with the highest similarity score.
     */
    private static String getBestMatch(String inputText, List<String> candidates) {
        String bestMatch = null;
        double bestScore = 0.6; // Minimum threshold

        for (String candidate : candidates) {
            double similarity = similarity(inputText, candidate);
            if (similarity > bestScore) {
                bestMatch = candidate;
                bestScore = similarity;
            }
        }

        return bestMatch;
    }

    /**
     * Calculate similarity between two strings using a simple ratio.
     */
    private static double similarity(String s1, String s2) {
        String longer = s1.length() > s2.length() ? s1 : s2;
        String shorter = s1.length() > s2.length() ? s2 : s1;

        if (longer.length() == 0) {
            return 1.0;
        }

        return (longer.length() - editDistance(longer, shorter)) / (double) longer.length();
    }

    /**
     * Calculate the edit distance between two strings.
     */
    private static int editDistance(String s1, String s2) {
        int[] costs = new int[s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            int lastValue = i;
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    costs[j] = j;
                } else if (j > 0) {
                    int newValue = costs[j - 1];
                    if (s1.charAt(i - 1) != s2.charAt(j - 1)) {
                        newValue = Math.min(Math.min(newValue, lastValue), costs[j]) + 1;
                    }
                    costs[j - 1] = lastValue;
                    lastValue = newValue;
                }
            }
            if (i > 0) {
                costs[s2.length()] = lastValue;
            }
        }
        return costs[s2.length()];
    }

    /**
     * Normalize phrases like 'go 30cm up' to 'go up 30cm'.
     */
    private static String normalizeInput(String inputText) {
        String normalized = inputText.replaceAll("(\\d+\\s?(cm|meters)?)\\s(up|down|left|right|forward|back)", "$3 $1");
        normalized = normalized.replaceAll("(\\d+\\s?(degrees?))\\s(clockwise|counterclockwise)", "$3 $1");
        return normalized.toLowerCase();
    }

    /**
     * Extract numeric parameters from text.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> extractParameters(String text) {
        Map<String, Object> params = new HashMap<>();


        // Degree extraction
        Pattern degreePattern = Pattern.compile("(\\d+)\\s?(degree|degrees|degre|degress|deg|degres)\\b");
        Matcher degreeMatcher = degreePattern.matcher(text);
        if (degreeMatcher.find()) {
            params.put("degrees", Integer.parseInt(degreeMatcher.group(1)));
            return params;
        }

        // Distance extraction
        Pattern distancePattern = Pattern.compile("(\\d+)\\s?(cm|meters)?");
        Matcher distanceMatcher = distancePattern.matcher(text);
        if (distanceMatcher.find()) {
            params.put("distance", Integer.parseInt(distanceMatcher.group(1)));
            return params;
        }


        // Direction extraction (f, b, l, r, etc.)
        Pattern directionPattern = Pattern.compile("\\b(back|forward|backward|backwards|foward|left|right|b|f|l|r)\\b");
        Matcher directionMatcher = directionPattern.matcher(text);
        if (directionMatcher.find()) {
            params.put("direction", String.valueOf(directionMatcher.group(1).charAt(0)));
            return params;
        }

        // Speed extraction
        Pattern speedPattern = Pattern.compile("(?:set\\s+(?:speed|spd|sped)\\s+to\\s+|(?:speed|spd|sped)\\s+|at\\s+(?:speed|spd|sped)\\s+)(\\d+)");
        Matcher speedMatcher = speedPattern.matcher(text);
        if (speedMatcher.find()) {
            params.put("speed", Integer.parseInt(speedMatcher.group(1)));
            return params;
        }

        return params;
    }

    /**
     * Map input text to a Tello SDK command.
     */
    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> mapTextToCommand(String inputText) {
        inputText = normalizeInput(inputText); // Normalize text
        String[] commandParts = inputText.split("\\b(?:and|then|,)(?=(?:[^\\(\\)]*[\\(\\)][^\\(\\)]*[\\(\\)])*[^\\(\\)]*$)");
        List<Map<String, Object>> results = new ArrayList<>();

        for (String part : commandParts) {
            part = part.trim();
            if (part.isEmpty()) {
                continue;
            }

            String[] degreeWords = {"degree", "degrees", "degre", "degress", "deg", "degres"};
            boolean containsDegrees = false;
            for (String word : degreeWords) {
                if (part.contains(word)) {
                    containsDegrees = true;
                    break;
                }
            }

            Map<String, Object> parameters = extractParameters(part);
            String distance = parameters.containsKey("distance") ? parameters.get("distance").toString() : "x";
            String degrees = parameters.containsKey("degrees") ? parameters.get("degrees").toString() : "x";
            String speed = parameters.containsKey("speed") ? parameters.get("speed").toString() : "x";

            // Replace position names with coordinates
            for (Object key : POSITIONS.keySet()) {
                String positionName = (String) key;
                if (part.contains(positionName)) {
                    JSONObject coordinates = (JSONObject) POSITIONS.get(positionName);
                    part = part.replace(positionName, "(" + coordinates.get("x") + ", " + coordinates.get("y") + ", " + coordinates.get("z") + ")");
                }
            }

            // Look for coordinates pattern
            Pattern coordPattern = Pattern.compile("\\((\\-?\\d+),\\s*(\\-?\\d+),\\s*(\\-?\\d+)\\)");
            Matcher coordMatcher = coordPattern.matcher(part);

            if (coordMatcher.find()) {
                String x1 = coordMatcher.group(1);
                String y1 = coordMatcher.group(2);
                String z1 = coordMatcher.group(3);

                // If it's a "curve" command, ensure the second set of coordinates exists
                if (part.contains("curve") && coordMatcher.find()) {
                    String x2 = coordMatcher.group(1);
                    String y2 = coordMatcher.group(2);
                    String z2 = coordMatcher.group(3);

                    Map<String, Object> commandMap = new HashMap<>();
                    commandMap.put("command", "curve " + x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2 + " " + speed);

                    Map<String, Object> coordParams = new HashMap<>();
                    List<List<String>> coords = new ArrayList<>();
                    coords.add(List.of(x1, y1, z1));
                    coords.add(List.of(x2, y2, z2));
                    coordParams.put("coordinates", coords);
                    coordParams.put("speed", speed);
                    commandMap.put("parameters", coordParams);

                    results.add(commandMap);
                } else {
                    Map<String, Object> commandMap = new HashMap<>();
                    commandMap.put("command", "go " + x1 + " " + y1 + " " + z1 + " " + speed);

                    Map<String, Object> coordParams = new HashMap<>();
                    coordParams.put("coordinates", List.of(x1, y1, z1));
                    coordParams.put("speed", speed);
                    commandMap.put("parameters", coordParams);

                    results.add(commandMap);
                }
                continue; // Prevents mistakenly assigning "speed x" separately
            }

            // Specific command checks
            if (part.contains("flip")) {
                Pattern flipPattern = Pattern.compile("\\bflip\\b(?:\\s+\\w+)*\\s+(left|right|forward|back|backwards)\\b");
                Matcher flipMatcher = flipPattern.matcher(part);
                if (flipMatcher.find()) {
                    String direction = String.valueOf(flipMatcher.group(1).charAt(0)); // Extract first letter of direction

                    Map<String, Object> commandMap = new HashMap<>();
                    commandMap.put("command", "flip " + direction);
                    commandMap.put("parameters", parameters);

                    results.add(commandMap);
                    continue;
                }
            }

            if (part.contains("up")) {
                Map<String, Object> commandMap = new HashMap<>();
                commandMap.put("command", "up " + distance);
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            if (part.contains("down")) {
                Map<String, Object> commandMap = new HashMap<>();
                commandMap.put("command", "down " + distance);
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            if (part.contains("left") || part.contains("turn left")) {
                Map<String, Object> commandMap = new HashMap<>();
                if (containsDegrees) { // If "degrees" is mentioned, prioritize rotation
                    commandMap.put("command", "ccw " + degrees);
                } else {
                    commandMap.put("command", "left " + distance);
                }
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            if (part.contains("right") || part.contains("turn right")) {
                Map<String, Object> commandMap = new HashMap<>();
                if (containsDegrees) { // If "degrees" is mentioned, prioritize rotation
                    commandMap.put("command", "cw " + degrees);
                } else {
                    commandMap.put("command", "right " + distance);
                }
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            if (part.contains("forward") || part.contains("ahead")) {
                Map<String, Object> commandMap = new HashMap<>();
                commandMap.put("command", "forward " + distance);
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            if (part.contains("back") || part.contains("backward")) {
                Map<String, Object> commandMap = new HashMap<>();
                commandMap.put("command", "back " + distance);
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            if (part.contains("counterclockwise") || part.contains("turn left")) {
                Map<String, Object> commandMap = new HashMap<>();
                commandMap.put("command", "ccw " + degrees);
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            if (part.contains("clockwise") || part.contains("turn right")) {
                Map<String, Object> commandMap = new HashMap<>();
                commandMap.put("command", "cw " + degrees);
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            if (part.contains("speed")) {
                Map<String, Object> commandMap = new HashMap<>();
                commandMap.put("command", "speed " + speed);
                commandMap.put("parameters", parameters);
                results.add(commandMap);
                continue;
            }

            // Attempt to find an exact match
            boolean matchFound = false;
            for (Object cmdKey : COMMANDS.keySet()) {
                String command = (String) cmdKey;
                List<String> phrases = (List<String>) COMMANDS.get(command);

                for (String phrase : phrases) {
                    String pattern = phrase.replaceAll("\\{x\\}", "(\\\\d+)");
                    pattern = pattern.replaceAll("\\{unit\\}", "(cm|meters)?");
                    if (part.matches(pattern)) {
                        Map<String, Object> commandMap = new HashMap<>();
                        commandMap.put("command", command);
                        commandMap.put("parameters", parameters);
                        results.add(commandMap);
                        matchFound = true;
                        break;
                    }
                }

                if (matchFound) {
                    break;
                }
            }

            // If no exact match, find closest match
            if (!matchFound) {
                Map<String, String> allPhrases = new HashMap<>();
                for (Object cmdKey : COMMANDS.keySet()) {
                    String command = (String) cmdKey;
                    List<String> phrases = (List<String>) COMMANDS.get(command);
                    for (String phrase : phrases) {
                        allPhrases.put(phrase, command);
                    }
                }

                String bestMatch = getBestMatch(part, new ArrayList<>(allPhrases.keySet()));
                if (bestMatch != null) {
                    String correctedCommand = allPhrases.get(bestMatch);
                    String correctedPart = bestMatch;
                    Map<String, Object> correctedParameters = extractParameters(correctedPart);

                    distance = correctedParameters.containsKey("distance") ? correctedParameters.get("distance").toString() : distance;
                    degrees = correctedParameters.containsKey("degrees") ? correctedParameters.get("degrees").toString() : degrees;
                    speed = correctedParameters.containsKey("speed") ? correctedParameters.get("speed").toString() : speed;

                    if (correctedCommand.contains("up")) {
                        correctedCommand = "up " + distance;
                    } else if (correctedCommand.contains("down")) {
                        correctedCommand = "down " + distance;
                    } else if (correctedCommand.contains("left") || correctedCommand.contains("turn left")) {
                        if (containsDegrees) { // Prioritize rotation
                            correctedCommand = "ccw " + degrees;
                        } else {
                            correctedCommand = "left " + distance;
                        }
                    } else if (correctedCommand.contains("right") || correctedCommand.contains("turn right")) {
                        if (containsDegrees) { // Prioritize rotation
                            correctedCommand = "cw " + degrees;
                        } else {
                            correctedCommand = "right " + distance;
                        }
                    } else if (correctedCommand.contains("forward")) {
                        correctedCommand = "forward " + distance;
                    } else if (correctedCommand.contains("back")) {
                        correctedCommand = "back " + distance;
                    } else if (correctedCommand.contains("cw")) {
                        correctedCommand = "cw " + degrees;
                    } else if (correctedCommand.contains("ccw")) {
                        correctedCommand = "ccw " + degrees;
                    } else if (correctedCommand.contains("speed")) {
                        correctedCommand = "speed " + speed;
                    }

                    boolean alreadyExists = false;
                    for (Map<String, Object> res : results) {
                        if (res.get("command").equals(correctedCommand)) {
                            alreadyExists = true;
                            break;
                        }
                    }

                    if (!alreadyExists) {
                        Map<String, Object> commandMap = new HashMap<>();
                        commandMap.put("command", correctedCommand);
                        commandMap.put("parameters", correctedParameters);
                        commandMap.put("corrected_to", bestMatch);
                        results.add(commandMap);
                    }
                }
            }
        }

        if (results.isEmpty()) {
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("error", "Command not recognized");
            results.add(errorMap);
        }

        return results;
    }


    /**
     * Predict commands for a batch of input texts.
     */
    public List<Map<String, Object>> predict(List<String> inputTexts) {
        List<Map<String, Object>> commands = new ArrayList<>();
        for (String text : inputTexts) {
            commands.addAll(mapTextToCommand(text)); // Add all command mappings from each text
        }
        return commands;
    }
}
