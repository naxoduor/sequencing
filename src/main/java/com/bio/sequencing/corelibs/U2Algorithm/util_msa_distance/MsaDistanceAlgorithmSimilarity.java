package com.bio.sequencing.corelibs.U2Algorithm.util_msa_distance;

public class MsaDistanceAlgorithmSimilarity
        extends MsaDistanceAlgorithm {

    public MsaDistanceAlgorithmSimilarity() {
        super("similarity", "Simple similarity");
    }

    @Override
    public double calculateDistance(
            String sequence1,
            String sequence2,
            boolean excludeGaps) {

        if (sequence1 == null || sequence2 == null ||
                sequence1.length() != sequence2.length()) {

            throw new IllegalArgumentException(
                    "Invalid aligned sequences");
        }

        int identical = 0;
        int compared = 0;

        for (int i = 0; i < sequence1.length(); i++) {

            char a = sequence1.charAt(i);
            char b = sequence2.charAt(i);

            if (excludeGaps &&
                    (a == '-' || b == '-')) {
                continue;
            }

            compared++;

            if (a == b) {
                identical++;
            }
        }

        if (compared == 0) {
            return 0.0;
        }

        return (double) identical / compared;
    }
}