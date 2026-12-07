package com.bio.sequencing.corelibs.U2Algorithm.util_msa_distance;

public class MsaDistanceAlgorithmHamming
        extends MsaDistanceAlgorithm {

    public MsaDistanceAlgorithmHamming() {
        super("hamming", "Hamming distance");
    }

    @Override
    public double calculateDistance(
            String sequence1,
            String sequence2,
            boolean excludeGaps) {

        validate(sequence1, sequence2);

        int differences = 0;
        int compared = 0;

        for (int i = 0; i < sequence1.length(); i++) {

            char a = sequence1.charAt(i);
            char b = sequence2.charAt(i);

            if (excludeGaps &&
                    (a == '-' || b == '-')) {
                continue;
            }

            compared++;

            if (a != b) {
                differences++;
            }
        }

        if (compared == 0) {
            return 0.0;
        }

        return (double) differences / compared;
    }

    private void validate(String a, String b) {

        if (a == null || b == null) {
            throw new IllegalArgumentException(
                    "Sequences cannot be null");
        }

        if (a.length() != b.length()) {
            throw new IllegalArgumentException(
                    "Aligned sequences must have equal lengths");
        }
    }
}