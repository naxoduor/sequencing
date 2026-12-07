package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

import java.util.List;

/**
 * UGENE-inspired implementation of the Levitsky MSA consensus algorithm.
 *
 * DNA-only algorithm using the extended IUPAC alphabet.
 */
public class MsaConsensusAlgorithmLevitsky {

    private static final char GAP = '-';

    /*
     * Bit representation:
     * A = 0001
     * C = 0010
     * G = 0100
     * T = 1000
     */
    private static final int A = 1;
    private static final int C = 2;
    private static final int G = 4;
    private static final int T = 8;

    private static final char[] IUPAC_SYMBOLS = {
            'A', 'C', 'G', 'T',
            'R', 'Y', 'S', 'W',
            'K', 'M', 'B', 'D',
            'H', 'V', 'N'
    };

    private static final int[] IUPAC_MASKS = {
            A,
            C,
            G,
            T,
            A | G,             // R
            C | T,             // Y
            C | G,             // S
            A | T,             // W
            G | T,             // K
            A | C,             // M
            C | G | T,         // B
            A | G | T,         // D
            A | C | T,         // H
            A | C | G,         // V
            A | C | G | T      // N
    };

    private int threshold = 50;

    public MsaConsensusAlgorithmLevitsky() {
    }

    public MsaConsensusAlgorithmLevitsky(int threshold) {
        setThreshold(threshold);
    }

    public String getId() {
        return "levitsky";
    }

    public String getName() {
        return "Levitsky";
    }

    public int getThreshold() {
        return threshold;
    }

    /**
     * UGENE documents a threshold range of 50%-100%
     * for the Levitsky algorithm.
     */
    public void setThreshold(int threshold) {
        if (threshold < 50 || threshold > 100) {
            throw new IllegalArgumentException(
                    "Levitsky threshold must be between 50 and 100");
        }

        this.threshold = threshold;
    }

    /**
     * Calculates the consensus string for the complete alignment.
     */
    public String calculateConsensus(MSA msa) {
        return calculateConsensus(msa, threshold);
    }

    /**
     * Calculates the consensus string using the supplied threshold.
     */
    public String calculateConsensus(
            MSA msa,
            double threshold) {

        validateAlignment(msa);
        validateThreshold(threshold);

        List<MSARow> rows = msa.getRows();

        int rowCount = rows.size();
        int alignmentLength =
                rows.get(0).getSequence().length();

        /*
         * First pass:
         * Calculate global frequencies for all 15 IUPAC symbols.
         *
         * A character contributes to every IUPAC symbol
         * whose nucleotide mask contains that character.
         */
        long[] globalFrequencies =
                calculateGlobalFrequencies(rows, alignmentLength);

        /*
         * Second pass:
         * Calculate consensus independently for each column,
         * using the global frequencies calculated above.
         */
        StringBuilder consensus =
                new StringBuilder(alignmentLength);

        for (int column = 0;
             column < alignmentLength;
             column++) {

            consensus.append(
                    calculateColumnConsensus(
                            rows,
                            column,
                            rowCount,
                            globalFrequencies,
                            threshold));
        }

        return consensus.toString();
    }

    /**
     * Calculates global frequencies for the extended DNA alphabet.
     */
    private long[] calculateGlobalFrequencies(
            List<MSARow> rows,
            int alignmentLength) {

        long[] frequencies =
                new long[IUPAC_SYMBOLS.length];

        for (MSARow row : rows) {

            String sequence = row.getSequence();

            for (int column = 0;
                 column < alignmentLength;
                 column++) {

                char nucleotide =
                        Character.toUpperCase(
                                sequence.charAt(column));

                int nucleotideMask =
                        getNucleotideMask(nucleotide);

                if (nucleotideMask == 0) {
                    continue;
                }

                for (int i = 0;
                     i < IUPAC_MASKS.length;
                     i++) {

                    int candidateMask = IUPAC_MASKS[i];

                    /*
                     * The observed nucleotide symbol must be
                     * contained in the candidate IUPAC symbol.
                     *
                     * Example:
                     * A contributes to A, W, R, M, V, H, D, N.
                     */
                    if ((candidateMask & nucleotideMask)
                            == nucleotideMask) {

                        frequencies[i]++;
                    }
                }
            }
        }

        return frequencies;
    }

    /**
     * Calculates consensus for one alignment column.
     */
    private char calculateColumnConsensus(
            List<MSARow> rows,
            int column,
            int rowCount,
            long[] globalFrequencies,
            double threshold) {

        int[] columnFrequencies =
                new int[IUPAC_SYMBOLS.length];

        /*
         * Count how many sequences support each IUPAC symbol.
         */
        for (MSARow row : rows) {

            char nucleotide =
                    Character.toUpperCase(
                            row.getSequence().charAt(column));

            int nucleotideMask =
                    getNucleotideMask(nucleotide);

            if (nucleotideMask == 0) {
                continue;
            }

            for (int i = 0;
                 i < IUPAC_MASKS.length;
                 i++) {

                int candidateMask = IUPAC_MASKS[i];

                if ((candidateMask & nucleotideMask)
                        == nucleotideMask) {

                    columnFrequencies[i]++;
                }
            }
        }

        /*
         * Filter symbols using the threshold.
         *
         * Keep a symbol when:
         *
         *     frequency / rowCount >= threshold / 100
         */
        long minimumGlobalFrequency = Long.MAX_VALUE;

        int selectedMask = 0;
        boolean found = false;

        for (int i = 0;
             i < IUPAC_SYMBOLS.length;
             i++) {

            int frequency = columnFrequencies[i];

            if (frequency == 0) {
                continue;
            }

            double percentage =
                    (frequency * 100.0) / rowCount;

            if (percentage < threshold) {
                continue;
            }

            long globalFrequency =
                    globalFrequencies[i];

            /*
             * Select the symbol with the lowest global frequency.
             */
            if (!found ||
                    globalFrequency < minimumGlobalFrequency) {

                minimumGlobalFrequency = globalFrequency;
                selectedMask = IUPAC_MASKS[i];
                found = true;

            } else if (globalFrequency == minimumGlobalFrequency) {

                /*
                 * Equally rare symbols are joined into
                 * one extended DNA alphabet symbol.
                 */
                selectedMask |= IUPAC_MASKS[i];
            }
        }

        if (!found) {
            return GAP;
        }

        return getIupacSymbol(selectedMask);
    }

    /**
     * Converts a nucleotide or IUPAC character to its bit mask.
     */
    private int getNucleotideMask(char nucleotide) {

        for (int i = 0;
             i < IUPAC_SYMBOLS.length;
             i++) {

            if (IUPAC_SYMBOLS[i] == nucleotide) {
                return IUPAC_MASKS[i];
            }
        }

        /*
         * U is treated as T for RNA-compatible input.
         * Gaps and unsupported characters have mask zero.
         */
        if (nucleotide == 'U') {
            return T;
        }

        return 0;
    }

    /**
     * Converts a nucleotide bit mask into an IUPAC symbol.
     */
    private char getIupacSymbol(int mask) {

        for (int i = 0;
             i < IUPAC_MASKS.length;
             i++) {

            if (IUPAC_MASKS[i] == mask) {
                return IUPAC_SYMBOLS[i];
            }
        }

        return GAP;
    }

    private void validateAlignment(MSA msa) {

        if (msa == null) {
            throw new IllegalArgumentException(
                    "MSA cannot be null");
        }

        if (msa.getRows().isEmpty()) {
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

    private void validateThreshold(double threshold) {

        if (threshold < 50.0 || threshold > 100.0) {
            throw new IllegalArgumentException(
                    "Threshold must be between 50% and 100%");
        }
    }
}