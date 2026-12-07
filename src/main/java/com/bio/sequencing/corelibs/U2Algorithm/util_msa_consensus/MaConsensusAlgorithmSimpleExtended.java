package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

import java.util.*;

public class MaConsensusAlgorithmSimpleExtended
        extends MsaConsensusAlgorithm {

    private static final char INVALID_CONS_CHAR = '\0';

    private static final int GAP = 1;
    private static final int A = 1 << 1;
    private static final int C = 1 << 2;
    private static final int G = 1 << 3;
    private static final int T = 1 << 4;

    private static final int W = A | T;
    private static final int R = A | G;
    private static final int M = A | C;
    private static final int K = T | G;
    private static final int Y = T | C;
    private static final int S = G | C;

    private static final int B = C | G | T;
    private static final int V = A | C | G;
    private static final int H = A | C | T;
    private static final int D = A | G | T;
    private static final int N = A | C | G | T | GAP;

    private static final Map<Character, Integer> FLAGS =
            createFlags();

    private static final LinkedHashMap<Integer, Character>
            FLAG_TO_CHARACTER = createReverseFlags();

    public MaConsensusAlgorithmSimpleExtended() {
        super("simple-extended", "Simple extended");
        setThreshold(100);
    }

    private void setThreshold(int i) {

    }

    private static Map<Character, Integer> createFlags() {

        Map<Character, Integer> map = new HashMap<>();

        map.put('-', GAP);

        map.put('A', A);
        map.put('C', C);
        map.put('G', G);
        map.put('T', T);

        map.put('W', W);
        map.put('R', R);
        map.put('M', M);
        map.put('K', K);
        map.put('Y', Y);
        map.put('S', S);

        map.put('B', B);
        map.put('V', V);
        map.put('H', H);
        map.put('D', D);
        map.put('N', N);

        return Collections.unmodifiableMap(map);
    }

    private static LinkedHashMap<Integer, Character>
    createReverseFlags() {

        LinkedHashMap<Integer, Character> map =
                new LinkedHashMap<>();

        map.put(0, '\0');
        map.put(GAP, '-');

        map.put(A, 'A');
        map.put(C, 'C');
        map.put(G, 'G');
        map.put(T, 'T');

        map.put(W, 'W');
        map.put(R, 'R');
        map.put(M, 'M');
        map.put(K, 'K');
        map.put(Y, 'Y');
        map.put(S, 'S');

        map.put(B, 'B');
        map.put(V, 'V');
        map.put(H, 'H');
        map.put(D, 'D');
        map.put(N, 'N');

        return map;
    }

    private int characterToFlag(char character) {

        return FLAGS.getOrDefault(
                Character.toUpperCase(character), 0);
    }

    private char flagsToCharacter(int flags) {

        for (Map.Entry<Integer, Character> entry :
                FLAG_TO_CHARACTER.entrySet()) {

            int candidate = entry.getKey();

            if ((flags & candidate) == flags) {
                return entry.getValue();
            }
        }

        return INVALID_CONS_CHAR;
    }

    private char mergeCharacters(List<Character> characters) {

        int mergedFlags = 0;

        for (char character : characters) {
            mergedFlags |= characterToFlag(character);
        }

        return flagsToCharacter(mergedFlags);
    }

    @Override
    public char calculateConsensus(
            MSA msa,
            int column,
            double threshold) {

        validateThreshold(threshold);

        List<MSARow> rows = msa.getRows();

        if (column < 0 ||
                rows.isEmpty() ||
                column >= rows.get(0).getSequence().length()) {

            throw new IllegalArgumentException(
                    "Invalid alignment column");
        }

        List<Character> columnCharacters =
                new ArrayList<>();

        for (MSARow row : rows) {

            String sequence = row.getSequence();

            if (sequence.length() !=
                    rows.get(0).getSequence().length()) {

                throw new IllegalArgumentException(
                        "MSA rows must have equal lengths");
            }

            columnCharacters.add(
                    Character.toUpperCase(
                            sequence.charAt(column))
            );
        }

        return calculateColumnConsensus(
                columnCharacters,
                threshold
        );
    }

    private char calculateColumnConsensus(
            List<Character> characters,
            double threshold) {

        // Frequency buckets sorted by frequency.
        TreeMap<Integer, List<Character>> frequencies =
                new TreeMap<>();

        for (char character : characters) {

            // Ignore characters outside the extended DNA alphabet.
            if (characterToFlag(character) == 0) {
                continue;
            }

            int count = 0;

            for (char other : characters) {

                if (character == other) {
                    count++;
                }
            }

            frequencies.computeIfAbsent(
                    count,
                    k -> new ArrayList<>()
            );

            List<Character> bucket =
                    frequencies.get(count);

            if (!bucket.contains(character)) {
                bucket.add(character);
            }
        }

        if (frequencies.isEmpty()) {
            return INVALID_CONS_CHAR;
        }

        // UGENE: ceil(number of rows * threshold / 100).
        int thresholdCount = (int) Math.ceil(
                characters.size() * threshold / 100.0
        );

        char bestCharacter = INVALID_CONS_CHAR;

        for (Map.Entry<Integer, List<Character>> entry :
                frequencies.descendingMap().entrySet()) {

            int frequency = entry.getKey();

            List<Character> bucket = entry.getValue();

            if (frequency >= thresholdCount &&
                    bucket.size() == 1) {

                return bucket.get(0);
            }

            if (frequency >= thresholdCount &&
                    bucket.size() > 1) {

                return mergeCharacters(bucket);
            }

            if (bucket.size() > 1 ||
                    (bucket.size() == 1 &&
                            bestCharacter != INVALID_CONS_CHAR)) {

                List<Character> merged =
                        new ArrayList<>(bucket);

                if (bestCharacter != INVALID_CONS_CHAR) {
                    merged.add(bestCharacter);
                }

                return mergeCharacters(merged);
            }

            if (bucket.size() == 1) {
                bestCharacter = bucket.get(0);
            }
        }

        return INVALID_CONS_CHAR;
    }

    private void validateThreshold(double threshold) {

        if (threshold < 50 || threshold > 100) {
            throw new IllegalArgumentException(
                    "Threshold must be between 50 and 100");
        }
    }

    @Override
    public String calculateConsensus(
            MSA msa,
            double threshold) {

        validateThreshold(threshold);

        List<MSARow> rows = msa.getRows();

        if (rows.isEmpty()) {
            return "";
        }

        int length = rows.get(0).getSequence().length();

        StringBuilder consensus =
                new StringBuilder(length);

        for (int column = 0; column < length; column++) {

            consensus.append(
                    calculateConsensus(msa, column, threshold)
            );
        }

        return consensus.toString();
    }
}