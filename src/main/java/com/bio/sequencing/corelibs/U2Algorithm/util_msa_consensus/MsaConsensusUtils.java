package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class MsaConsensusUtils {

    public static final char GAP = '-';

    private MsaConsensusUtils() {
    }

    /*
     * Represents a region of alignment columns.
     * start is zero-based; length is the number of columns.
     */
    public record AlignmentRegion(int start, int length) {

        public int end() {
            return start + length;
        }
    }

    /*
     * Result of unpackConsensusCharsFromInt().
     */
    public record UnpackedConsensus(
            char[] characters,
            int[] percentageRanges) {
    }

    /*
     * Result of getColumnFreqs().
     *
     * maxChar is the most frequent non-gap character.
     * nonGapChars is the total count of non-gap characters.
     */
    public record ColumnFrequencies(
            int maxChar,
            int nonGapChars,
            int[] frequencies) {
    }

    /*
     * Used internally to reproduce Qt's QPair<int,char>
     * sorting behavior.
     */
    private record CharacterFrequency(
            int count,
            char character) {
    }

    // ---------------------------------------------------------
    // 1. updateConsensus
    // ---------------------------------------------------------

    /**
     * Updates the complete consensus string.
     */
    public static void updateConsensus(
            MSA msa,
            StringBuilder consensus,
            MsaConsensusAlgorithmStrict algorithm) {

        if (msa == null || algorithm == null ||
                consensus == null) {
            throw new IllegalArgumentException(
                    "Arguments cannot be null");
        }

        int alignmentLength = getAlignmentLength(msa);

        updateConsensus(
                msa,
                new AlignmentRegion(0, alignmentLength),
                consensus,
                algorithm);
    }

    /**
     * Updates consensus for a single region.
     *
     * Characters outside the region remain unchanged.
     */
    public static void updateConsensus(
            MSA msa,
            AlignmentRegion region,
            StringBuilder consensus,
            MsaConsensusAlgorithm algorithm) {

        updateConsensus(
                msa,
                List.of(region),
                consensus,
                algorithm);
    }

    /**
     * Updates consensus for multiple regions.
     */
    public static void updateConsensus(
            MSA msa,
            List<AlignmentRegion> regions,
            StringBuilder consensus,
            MsaConsensusAlgorithm algorithm) {

        if (msa == null || regions == null ||
                consensus == null || algorithm == null) {
            throw new IllegalArgumentException(
                    "Arguments cannot be null");
        }

        if (msa.getRows().isEmpty()) {
            return;
        }

        int alignmentLength = getAlignmentLength(msa);

        /*
         * UGENE resizes the consensus to the alignment length
         * before calculating selected regions.
         */
        resize(consensus, alignmentLength, '\0');

        for (AlignmentRegion region : regions) {

            if (region.start() < 0 ||
                    region.length() < 0 ||
                    region.end() > alignmentLength) {

                throw new IndexOutOfBoundsException(
                        "Invalid consensus region: " + region);
            }

            for (int column = region.start();
                 column < region.end();
                 column++) {

                consensus.setCharAt(
                        column,
                        algorithm.getConsensusChar(msa, column));
            }
        }
    }

    private static void resize(
            StringBuilder builder,
            int newLength,
            char fillCharacter) {

        if (builder.length() > newLength) {
            builder.setLength(newLength);

        } else {
            while (builder.length() < newLength) {
                builder.append(fillCharacter);
            }
        }
    }

    // ---------------------------------------------------------
    // 2. getConsensusPercentTip
    // ---------------------------------------------------------

    /**
     * Creates an HTML tooltip displaying the percentage and
     * count of the most frequent characters in one column.
     *
     * Only uppercase A-Z characters are included in the
     * character frequency table. Non-letter characters are
     * counted as gaps/other symbols.
     */
    public static String getConsensusPercentTip(
            MSA msa,
            int position,
            int minReportPercent,
            int maxReportChars,
            boolean ignoreLeadingTrailingGaps) {

        if (msa == null || msa.getRows().isEmpty()) {
            return "";
        }

        int alignmentLength = getAlignmentLength(msa);

        if (alignmentLength == 0) {
            return "";
        }

        if (position < 0 || position >= alignmentLength) {
            throw new IndexOutOfBoundsException(
                    "Invalid column: " + position);
        }

        int[] frequencies = new int[26];

        int sequenceCount = msa.getRows().size();
        int gaps = 0;

        for (int rowIndex = 0;
             rowIndex < msa.getRows().size();
             rowIndex++) {

            char c = getCharAt(msa, rowIndex, position);

            if (c >= 'A' && c <= 'Z') {

                frequencies[c - 'A']++;

            } else {

                if (ignoreLeadingTrailingGaps &&
                        isLeadingOrTrailingGap(
                                msa, rowIndex, position)) {

                    sequenceCount--;
                    continue;
                }

                gaps++;
            }
        }

        if (sequenceCount == 0) {
            return "";
        }

        List<CharacterFrequency> sorted =
                new ArrayList<>();

        for (int i = 0; i < frequencies.length; i++) {
            sorted.add(
                    new CharacterFrequency(
                            frequencies[i],
                            (char) ('A' + i)));
        }

        /*
         * Original C++ sorts QPair<int,char> ascending,
         * then iterates backwards.
         *
         * Therefore ties are displayed in descending
         * character order.
         */
        sorted.sort(
                Comparator.comparingInt(
                                CharacterFrequency::count)
                        .thenComparingInt(
                                cf -> cf.character()));

        double percentMultiplier =
                100.0 / sequenceCount;

        StringBuilder html =
                new StringBuilder("<table cellspacing=7>");

        int reported = 0;

        for (int i = sorted.size() - 1; i >= 0; i--) {

            CharacterFrequency frequency = sorted.get(i);

            int count = frequency.count();

            double percentage =
                    count * percentMultiplier;

            if (percentage < minReportPercent ||
                    percentage < 1.0 / sequenceCount) {
                break;
            }

            if (reported == maxReportChars) {
                break;
            }

            html.append("<tr><td><b>")
                    .append(frequency.character())
                    .append("</b></td>");

            html.append("<td align=right>")
                    .append(formatOneDecimal(percentage))
                    .append("%</td>");

            html.append("<td align=right>")
                    .append(count)
                    .append("</td></tr>");

            reported++;
        }

        if (reported == 0) {
            return "";
        }

        if (reported == maxReportChars) {
            html.append(
                    "<tr><td colspan=3>...</td></tr>");
        }

        if (gaps != 0) {

            double gapPercentage =
                    gaps * percentMultiplier;

            html.append("<tr><td><b>Gaps:</b></td>");

            html.append("<td align=right>")
                    .append(formatOneDecimal(gapPercentage))
                    .append("%</td>");

            html.append("<td align=right>")
                    .append(gaps)
                    .append("</td></tr>");
        }

        html.append("</table>");

        return html.toString();
    }

    private static String formatOneDecimal(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    // ---------------------------------------------------------
    // 3. getColumnFreqs
    // ---------------------------------------------------------

    /**
     * Computes character frequencies for a column.
     *
     * Returns the most frequent non-gap character.
     *
     * If seqIndexes is empty, all rows are used.
     * Otherwise, only the selected row indexes are used.
     *
     * Frequencies are stored in an array of 256 entries,
     * matching the original C++ unsigned-char implementation.
     */
    public static ColumnFrequencies getColumnFreqs(
            MSA msa,
            int position,
            int[] seqIndexes) {

        if (msa == null) {
            throw new IllegalArgumentException(
                    "MSA cannot be null");
        }

        int alignmentLength = getAlignmentLength(msa);

        if (position < 0 || position >= alignmentLength) {
            throw new IndexOutOfBoundsException(
                    "Invalid column: " + position);
        }

        int[] frequencies = new int[256];

        int nonGapChars = 0;
        int maxChar = 0;
        int maxCharFrequency = 0;

        int rowCount = seqIndexes == null ||
                seqIndexes.length == 0
                ? msa.getRows().size()
                : seqIndexes.length;

        for (int i = 0; i < rowCount; i++) {

            int rowIndex = seqIndexes == null ||
                    seqIndexes.length == 0
                    ? i
                    : seqIndexes[i];

            char c = getCharAt(msa, rowIndex, position);

            if (c > 255) {
                throw new IllegalArgumentException(
                        "Character outside byte range: " + c);
            }

            int unsignedChar = c;

            int count = ++frequencies[unsignedChar];

            if (c != GAP) {

                if (count > maxCharFrequency) {
                    maxCharFrequency = count;
                    maxChar = unsignedChar;
                }

                nonGapChars++;
            }
        }

        return new ColumnFrequencies(
                maxChar,
                nonGapChars,
                frequencies);
    }

    // ---------------------------------------------------------
    // 4. packConsensusCharsToInt
    // ---------------------------------------------------------

    /**
     * Packs up to four most frequent A-Z characters into
     * a 32-bit value.
     *
     * Each byte contains:
     *   3 high bits: percentage range
     *   5 low bits : character offset from 'A'
     *
     * mask4 must contain four descending thresholds,
     * for example: {100, 75, 50, 33}.
     *
     * gapsAffectPercents controls whether gaps are included
     * in the percentage denominator.
     *
     * Returns a long containing an unsigned 32-bit value.
     */
    public static long packConsensusCharsToInt(
            MSA msa,
            int position,
            int[] mask4,
            boolean gapsAffectPercents) {

        if (mask4 == null || mask4.length != 4) {
            throw new IllegalArgumentException(
                    "mask4 must contain exactly four values");
        }

        validateMasks(mask4);

        if (msa == null) {
            throw new IllegalArgumentException(
                    "MSA cannot be null");
        }

        int rowCount = msa.getRows().size();

        if (position < 0 ||
                position >= getAlignmentLength(msa)) {

            throw new IndexOutOfBoundsException(
                    "Invalid column: " + position);
        }

        int[] frequencies = new int[26];

        int nonGapCount = 0;

        for (int row = 0; row < rowCount; row++) {

            char c = getCharAt(msa, row, position);

            if (c >= 'A' && c <= 'Z') {
                frequencies[c - 'A']++;
                nonGapCount++;
            }
        }

        /*
         * UGENE special value when gaps are excluded
         * and there are no non-gap characters.
         */
        if (!gapsAffectPercents && nonGapCount == 0) {
            return 0xE0E0E0E0L;
        }

        List<CharacterFrequency> sorted =
                new ArrayList<>();

        for (int i = 0; i < frequencies.length; i++) {
            sorted.add(
                    new CharacterFrequency(
                            frequencies[i],
                            (char) ('A' + i)));
        }

        sorted.sort(
                Comparator.comparingInt(
                                CharacterFrequency::count)
                        .thenComparingInt(
                                cf -> cf.character()));

        int denominator = gapsAffectPercents
                ? rowCount
                : nonGapCount;

        double percentMultiplier =
                100.0 / denominator;

        long result = 0;

        for (int i = 0; i < 4; i++) {

            CharacterFrequency frequency =
                    sorted.get(sorted.size() - i - 1);

            int percentage = (int) (
                    frequency.count() * percentMultiplier);

            int rangeBits;

            if (percentage >= mask4[0]) {
                rangeBits = 0;
            } else if (percentage >= mask4[1]) {
                rangeBits = 1;
            } else if (percentage >= mask4[2]) {
                rangeBits = 2;
            } else if (percentage >= mask4[3]) {
                rangeBits = 3;
            } else {
                rangeBits = 4;
            }

            int charValue = rangeBits == 4
                    ? 0
                    : frequency.character() - 'A';

            int packedByte =
                    (rangeBits << 5) | charValue;

            result |= ((long) packedByte) << (8 * i);
        }

        return result & 0xFFFFFFFFL;
    }

    private static void validateMasks(int[] masks) {

        for (int i = 0; i < masks.length; i++) {

            if (masks[i] < 25 || masks[i] > 100) {
                throw new IllegalArgumentException(
                        "Mask thresholds must be between 25 and 100");
            }

            if (i > 0 && masks[i] > masks[i - 1]) {
                throw new IllegalArgumentException(
                        "Mask thresholds must be descending");
            }
        }
    }

    // ---------------------------------------------------------
    // 5. unpackConsensusCharsFromInt
    // ---------------------------------------------------------

    /**
     * Decodes the packed 32-bit consensus value.
     *
     * Each byte:
     *   mask position = byte >>> 5
     *   character = (byte & 0x1F) + 'A'
     *
     * A mask position of 4 means no character.
     */
    public static UnpackedConsensus unpackConsensusCharsFromInt(
            long value) {

        char[] characters = new char[4];
        int[] maskPositions = new int[4];

        for (int i = 0; i < 4; i++) {

            int byteValue =
                    (int) ((value >>> (i * 8)) & 0xFF);

            int maskPosition = byteValue >>> 5;

            maskPositions[i] = maskPosition;

            characters[i] = maskPosition < 4
                    ? (char) ((byteValue & 0x1F) + 'A')
                    : 0;
        }

        return new UnpackedConsensus(
                characters,
                maskPositions);
    }

    // ---------------------------------------------------------
    // Internal helpers
    // ---------------------------------------------------------

    private static int getAlignmentLength(MSA msa) {

        if (msa == null || msa.getRows().isEmpty()) {
            return 0;
        }

        return msa.getRows()
                .get(0)
                .getSequence()
                .length();
    }

    private static char getCharAt(
            MSA msa,
            int rowIndex,
            int column) {

        if (rowIndex < 0 ||
                rowIndex >= msa.getRows().size()) {

            throw new IndexOutOfBoundsException(
                    "Invalid row index: " + rowIndex);
        }

        return msa.getRows()
                .get(rowIndex)
                .getSequence()
                .charAt(column);
    }

    private static boolean isLeadingOrTrailingGap(
            MSA msa,
            int rowIndex,
            int column) {

        String sequence = msa.getRows()
                .get(rowIndex)
                .getSequence();

        if (sequence.charAt(column) == GAP) {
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

        return false;
    }
}