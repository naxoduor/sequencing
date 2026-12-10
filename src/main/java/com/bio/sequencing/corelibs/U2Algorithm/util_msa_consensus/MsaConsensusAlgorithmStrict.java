package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Java implementation of UGENE MsaConsensusAlgorithmStrict.
 *
 * Strict consensus:
 * - Finds the most frequent non-gap character in each column.
 * - Returns the character if its frequency meets the threshold.
 * - Otherwise returns '-'.
 *
 * The threshold denominator includes gaps.
 */
public class MsaConsensusAlgorithmStrict {

    public static final char GAP = '-';
    public static final char INVALID_CONS_CHAR = '\0';

    private int threshold = 100;

    private final boolean ignoreTrailingAndLeadingGaps;

    public MsaConsensusAlgorithmStrict() {
        this(false);
    }

    public MsaConsensusAlgorithmStrict(
            boolean ignoreTrailingAndLeadingGaps) {

        this.ignoreTrailingAndLeadingGaps =
                ignoreTrailingAndLeadingGaps;
    }

    public MsaConsensusAlgorithmStrict(
            int threshold,
            boolean ignoreTrailingAndLeadingGaps) {

        setThreshold(threshold);

        this.ignoreTrailingAndLeadingGaps =
                ignoreTrailingAndLeadingGaps;
    }

    public String getId() {
        return "strict";
    }

    public String getName() {
        return "Strict";
    }

    public String getDescription() {
        return "Returns a gap character when the frequency " +
                "of the most frequent non-gap character " +
                "is below the specified threshold.";
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        if (threshold < 1 || threshold > 100) {
            throw new IllegalArgumentException(
                    "Threshold must be between 1 and 100");
        }

        this.threshold = threshold;
    }

    /**
     * Calculates consensus for one alignment column.
     */
    public char getConsensusChar(MSA msa, int column) {

        validateAlignment(msa);

        int alignmentLength =
                msa.getRows().get(0).getSequence().length();

        if (column < 0 || column >= alignmentLength) {
            throw new IndexOutOfBoundsException(
                    "Invalid alignment column: " + column);
        }

        List<MSARow> selectedRows =
                pickRowsToUseInConsensus(msa, column);

        /*
         * UGENE returns an invalid consensus character if
         * leading/trailing-gap exclusion leaves no rows.
         */
        if (ignoreTrailingAndLeadingGaps &&
                selectedRows.isEmpty()) {

            return INVALID_CONS_CHAR;
        }

        List<MSARow> rowsToProcess =
                ignoreTrailingAndLeadingGaps
                        ? selectedRows
                        : msa.getRows();

        int nSeq = rowsToProcess.size();

        /*
         * UGENE's getColumnFreqs counts every character,
         * including gaps, but selects the most frequent
         * NON-GAP character as topChar.
         *
         * A HashMap alone does not preserve UGENE's
         * first-occurrence tie-breaking, so we explicitly
         * update the winner only when count > maxCount.
         */
        Map<Character, Integer> frequencies =
                new HashMap<>();

        char topChar = 0;
        int maxCount = 0;

        for (MSARow row : rowsToProcess) {

            char current =
                    row.getSequence().charAt(column);

            int count =
                    frequencies.merge(current, 1, Integer::sum);

            if (current != GAP && count > maxCount) {
                maxCount = count;
                topChar = current;
            }
        }

        /*
         * The threshold is calculated against ALL selected
         * rows, including rows containing gaps.
         */
        double requiredCount =
                (threshold / 100.0) * nSeq;

        if (maxCount < requiredCount) {
            return GAP;
        }

        return topChar;
    }

    /**
     * Calculates the complete consensus string.
     */
    public String calculateConsensus(MSA msa) {

        validateAlignment(msa);

        int alignmentLength =
                msa.getRows().get(0).getSequence().length();

        StringBuilder consensus =
                new StringBuilder(alignmentLength);

        for (int column = 0;
             column < alignmentLength;
             column++) {

            consensus.append(
                    getConsensusChar(msa, column));
        }

        return consensus.toString();
    }

    /**
     * Selects rows after optionally ignoring leading
     * and trailing gaps at the specified column.
     *
     * A gap is ignored if all characters before it
     * or all characters after it are also gaps.
     */
    private List<MSARow> pickRowsToUseInConsensus(
            MSA msa,
            int column) {

        List<MSARow> selected =
                new ArrayList<>();

        if (!ignoreTrailingAndLeadingGaps) {
            return selected;
        }

        for (MSARow row : msa.getRows()) {

            String sequence = row.getSequence();

            if (!isLeadingOrTrailingGap(sequence, column)) {
                selected.add(row);
            }
        }

        return selected;
    }

    private boolean isLeadingOrTrailingGap(
            String sequence,
            int column) {

        if (sequence.charAt(column) != GAP) {
            return false;
        }

        boolean leading = true;

        for (int i = 0; i < column; i++) {
            if (sequence.charAt(i) != GAP) {
                leading = false;
                break;
            }
        }

        boolean trailing = true;

        for (int i = column + 1;
             i < sequence.length();
             i++) {

            if (sequence.charAt(i) != GAP) {
                trailing = false;
                break;
            }
        }

        return leading || trailing;
    }

    private void validateAlignment(MSA msa) {

        if (msa == null || msa.getRows().isEmpty()) {
            throw new IllegalArgumentException(
                    "MSA must contain at least one sequence");
        }

        int expectedLength =
                msa.getRows().get(0).getSequence().length();

        for (MSARow row : msa.getRows()) {

            if (row.getSequence().length() != expectedLength) {
                throw new IllegalArgumentException(
                        "All MSA rows must have equal length");
            }
        }
    }
}