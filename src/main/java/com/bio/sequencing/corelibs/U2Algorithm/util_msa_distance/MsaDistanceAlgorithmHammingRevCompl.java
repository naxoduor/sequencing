package com.bio.sequencing.corelibs.U2Algorithm.util_msa_distance;

public class MsaDistanceAlgorithmHammingRevCompl
        extends MsaDistanceAlgorithm {

    private final MsaDistanceAlgorithmHamming hamming =
            new MsaDistanceAlgorithmHamming();

    public MsaDistanceAlgorithmHammingRevCompl() {
        super("hamming_revcompl",
                "Hamming distance (reverse complement)");
    }

    @Override
    public double calculateDistance(
            String sequence1,
            String sequence2,
            boolean excludeGaps) {

        double forward = hamming.calculateDistance(
                sequence1,
                sequence2,
                excludeGaps
        );

        String reverseComplement =
                reverseComplement(sequence2);

        double reverse = hamming.calculateDistance(
                sequence1,
                reverseComplement,
                excludeGaps
        );

        return Math.min(forward, reverse);
    }

    private String reverseComplement(String sequence) {

        StringBuilder result = new StringBuilder();

        for (int i = sequence.length() - 1; i >= 0; i--) {

            char base = Character.toUpperCase(
                    sequence.charAt(i));

            switch (base) {
                case 'A' -> result.append('T');
                case 'T' -> result.append('A');
                case 'G' -> result.append('C');
                case 'C' -> result.append('G');
                case 'U' -> result.append('A');
                case 'N' -> result.append('N');
                case '-' -> result.append('-');
                default -> throw new IllegalArgumentException(
                        "Unsupported DNA character: " + base);
            }
        }

        return result.toString();
    }
}