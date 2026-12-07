package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

import java.util.ArrayList;
import java.util.List;

public class MsaConsensusAlgorithmDefault {

    public static final char GAP = '-';
    public static final char INVALID = '\0';
    public static final char AMBIGUOUS = '+';

    private int threshold = 100;

    private final boolean ignoreTrailingAndLeadingGaps;

    public MsaConsensusAlgorithmDefault() {
        this(false);
    }

    public MsaConsensusAlgorithmDefault(
            boolean ignoreTrailingAndLeadingGaps) {

        this.ignoreTrailingAndLeadingGaps =
                ignoreTrailingAndLeadingGaps;
    }

    public String getId() {
        return "default";
    }

    public String getName() {
        return "Default";
    }

    public String getDescription() {
        return "Based on the JalView algorithm. " +
                "Returns '+' when two characters have equal " +
                "highest frequency. Returns lowercase characters " +
                "when their frequency is below the threshold.";
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = Math.max(1, Math.min(100, threshold));
    }

    public char getConsensusChar(MSA msa, int column) {
        return getConsensusCharAndScore(msa, column).character();
    }

    public ConsensusResult getConsensusCharAndScore(
            MSA msa,
            int column) {

        if (msa == null || msa.getRows().isEmpty()) {
            return new ConsensusResult(INVALID, 0);
        }

        List<MSARow> rows = msa.getRows();

        int alignmentLength =
                rows.get(0).getSequence().length();

        if (column < 0 || column >= alignmentLength) {
            throw new IndexOutOfBoundsException(
                    "Invalid alignment column: " + column);
        }

        List<MSARow> selectedRows =
                pickRowsToUseInConsensus(rows, column);

        if (ignoreTrailingAndLeadingGaps &&
                selectedRows.isEmpty()) {

            return new ConsensusResult(INVALID, 0);
        }

        int nSeq = selectedRows.isEmpty()
                ? rows.size()
                : selectedRows.size();

        /*
         * UGENE counts uppercase alphabetic characters A-Z.
         * Gaps and other non-alphabetic symbols are not counted.
         */
        int[] frequencies = new int[26];

        for (MSARow row : selectedRows.isEmpty()
                ? rows
                : selectedRows) {

            String sequence = row.getSequence();

            if (sequence.length() != alignmentLength) {
                throw new IllegalArgumentException(
                        "All MSA rows must have equal length");
            }

            char c = Character.toUpperCase(
                    sequence.charAt(column));

            if (c >= 'A' && c <= 'Z') {
                frequencies[c - 'A']++;
            }
        }

        /*
         * Find the highest and second-highest frequencies.
         */
        int highest = 0;
        int secondHighest = 0;
        char highestCharacter = GAP;

        for (int i = 0; i < frequencies.length; i++) {

            int count = frequencies[i];

            if (count > highest) {
                secondHighest = highest;
                highest = count;
                highestCharacter = (char) ('A' + i);

            } else if (count > secondHighest) {
                secondHighest = count;
            }
        }

        char consensus;
        int score;

        /*
         * Same conditions as UGENE:
         *
         * p1 == 0:
         *     no alphabetic character in the column.
         *
         * p1 == 1 && nSeq > 1:
         *     no character has sufficient support.
         */
        if (highest == 0 ||
                (highest == 1 && nSeq > 1)) {

            consensus = GAP;
            score = 0;

        } else {

            /*
             * Equal highest frequencies produce '+'.
             */
            consensus = secondHighest == highest
                    ? AMBIGUOUS
                    : highestCharacter;

            score = highest;
        }

        /*
         * Lowercase a selected residue when its count
         * is below the configured percentage threshold.
         */
        int minimumCount =
                (int) ((threshold / 100.0) * nSeq);

        if (score < minimumCount &&
                consensus >= 'A' &&
                consensus <= 'Z') {

            consensus = Character.toLowerCase(consensus);
        }

        return new ConsensusResult(consensus, score);
    }

    public String calculateConsensus(MSA msa) {

        if (msa == null || msa.getRows().isEmpty()) {
            return "";
        }

        int length =
                msa.getRows().get(0).getSequence().length();

        StringBuilder consensus =
                new StringBuilder(length);

        for (int column = 0; column < length; column++) {
            consensus.append(
                    getConsensusChar(msa, column));
        }

        return consensus.toString();
    }

    private List<MSARow> pickRowsToUseInConsensus(
            List<MSARow> rows,
            int column) {

        if (!ignoreTrailingAndLeadingGaps) {
            return List.of();
        }

        List<MSARow> selected = new ArrayList<>();

        for (MSARow row : rows) {

            String sequence = row.getSequence();

            if (!isTrailingOrLeadingGap(sequence, column)) {
                selected.add(row);
            }
        }

        return selected;
    }

    private boolean isTrailingOrLeadingGap(
            String sequence,
            int column) {

        /*
         * A gap is leading if every character before it
         * is also a gap.
         */
        boolean leading = true;

        for (int i = 0; i < column; i++) {
            if (sequence.charAt(i) != GAP) {
                leading = false;
                break;
            }
        }

        /*
         * A gap is trailing if every character after it
         * is also a gap.
         */
        boolean trailing = true;

        for (int i = column + 1; i < sequence.length(); i++) {
            if (sequence.charAt(i) != GAP) {
                trailing = false;
                break;
            }
        }

        return sequence.charAt(column) == GAP &&
                (leading || trailing);
    }

    public record ConsensusResult(
            char character,
            int score) {
    }
}