package com.dronecommands.algorithm;

import android.util.Log;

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
        final var input = getter.get(data);
        final var ret = new DistancePair<>(calculator.calculate(query, input), data);
        Log.d("DISTANCE", "Distance to " + input + " is " + ret.distance());
        return ret;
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

    public record DamerauLevenshteinDistance(
            SingleCostCalculator insertCost,
            SingleCostCalculator deleteCost,
            DoubleCostCalculator substituteCost,
            DoubleCostCalculator transposeCost,
            boolean caseSensitive
    ) implements EditDistanceCalculator {
        @Override
        public double calculate(String a, String b) {
            final var lengthA = a.length();
            final var lengthB = b.length();
            final var d = new double[lengthA + 1][lengthB + 1];

            for (int i = 0; i < lengthA + 1; i++) {
                d[i][0] = i;
            }
            for (int j = 0; j < lengthB + 1; j++) {
                d[0][j] = j;
            }

            for (int i = 1; i <= lengthA; i++) {
                for (int j = 1; j <= lengthB; j++) {
                    final var ai = a.charAt(i - 1);
                    final var bj = b.charAt(j - 1);

                    final var cost = ai == bj ? 0 : substituteCost.calculate(ai, bj);
                    d[i][j] = Math.min(Math.min(
                                    d[i - 1][j] + deleteCost.calculate(ai),
                                    d[i][j - 1] + insertCost.calculate(bj)
                            ),
                            d[i - 1][j - 1] + cost);
                    if (i > 1 && j > 1) {
                        final var aprev = a.charAt(i - 2);
                        final var bprev = b.charAt(j - 2);
                        if (ai == bprev && aprev == bj) {
                            d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + transposeCost().calculate(ai, bj));
                        }
                    }
                }
            }

            return d[lengthA][lengthB];
        }
    }

    public record LevenshteinDistance(
            SingleCostCalculator insertCost,
            SingleCostCalculator deleteCost,
            DoubleCostCalculator substituteCost,
            boolean caseSensitive
    ) implements EditDistanceCalculator {
        @Override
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
