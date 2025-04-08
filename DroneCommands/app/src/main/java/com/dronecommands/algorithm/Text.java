package com.dronecommands.algorithm;

import java.util.ArrayList;

public final class Text {
    public static <T> ArrayList<DistancePair<T>> textDistances(
            String query,
            T[] data,
            TextGetter<T> getter,
            EditDistanceCalculator calculator
    ) {
        final var ret = new ArrayList<DistancePair<T>>();
        ret.ensureCapacity(data.length);
        for (final var d : data) {
            ret.add(textDistance(query, d, getter, calculator));
        }
        return ret;
    }

    static <T> DistancePair<T> textDistance(
            String query,
            T data,
            TextGetter<T> getter,
            EditDistanceCalculator calculator
    ) {
        return new DistancePair<>(calculator.calculate(query, getter.get(data)), data);
    }

    public interface EditDistanceCalculator {
        double calculate(String s, String t);
    }


    public interface SingleCostCalculator {
        double calculate(char c);
    }

    public interface DoubleCostCalculator {
        double calculate(char a, char b);
    }

    public interface TextGetter<T> {
        String get(T self);
    }

    public record LevenshteinDistance(
            SingleCostCalculator insertCost,
            SingleCostCalculator deleteCost,
            DoubleCostCalculator substituteCost,
            boolean caseSensitive
    ) implements EditDistanceCalculator {
        public double calculate(
                final String source,
                final String target
        ) {
            final var s = caseSensitive ? source : source.toLowerCase();
            final var t = caseSensitive ? target : target.toLowerCase();

            final var m = s.length();
            final var n = t.length();

            final var v = new double[2][n + 1];

            for (int i = 0; i < n + 1; i++) {
                v[0][i] = i;
            }

            for (int i = 0; i < m; i++) {
                v[1][0] = i + 1;

                for (int j = 0; j < n; j++) {
                    final var si = s.charAt(i);
                    final var tj = t.charAt(j);

                    final var deletionCost = v[0][j + 1] + deleteCost.calculate(si);
                    final var insertionCost = v[1][j] + insertCost.calculate(tj);
                    final var substitutionCost =
                            si == tj
                                    ? v[0][j]
                                    : v[0][j] + substituteCost.calculate(si, tj);
                    v[1][j + 1] = Math.min(Math.min(deletionCost, insertionCost), substitutionCost);
                }

                final var tmp = v[0];
                v[0] = v[1];
                v[1] = tmp;
            }

            return v[0][n];
        }
    }

    public record DistancePair<T>(double distance, T data) implements Comparable<DistancePair<T>> {
        @Override
        public int compareTo(DistancePair<T> o) {
            return Double.compare(distance, o.distance);
        }
    }
}
