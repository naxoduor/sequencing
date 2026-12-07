package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

public class FMatrix {

    private final SubstitutionMatrix substitutionMatrix;
    private final float gapPenalty;

    private float[][] matrix;

    public FMatrix(
            SubstitutionMatrix substitutionMatrix,
            float gapPenalty) {

        this.substitutionMatrix = substitutionMatrix;
        this.gapPenalty = gapPenalty;
    }

    public void calculate(String seq1, String seq2) {

        int h = seq1.length() + 1;
        int w = seq2.length() + 1;

        matrix = new float[h][w];

        // Initialize first column.
        for (int i = 0; i < h; i++) {
            matrix[i][0] = gapPenalty * i;
        }

        // Initialize first row.
        for (int j = 0; j < w; j++) {
            matrix[0][j] = gapPenalty * j;
        }

        // Calculate dynamic programming matrix.
        for (int i = 1; i < h; i++) {

            for (int j = 1; j < w; j++) {

                float match =
                        matrix[i - 1][j - 1]
                                + substitutionMatrix.getScore(
                                seq1.charAt(i - 1),
                                seq2.charAt(j - 1)
                        );

                float deletion =
                        matrix[i - 1][j] + gapPenalty;

                float insertion =
                        matrix[i][j - 1] + gapPenalty;

                matrix[i][j] = Math.max(
                        match,
                        Math.max(deletion, insertion)
                );
            }
        }
    }

    public float getFValue(int i, int j) {
        return matrix[i][j];
    }

    public float getAlignmentScore() {
        return matrix[matrix.length - 1]
                [matrix[0].length - 1];
    }
}