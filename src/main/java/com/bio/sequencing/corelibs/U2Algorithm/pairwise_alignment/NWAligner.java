package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;

public class NWAligner extends PairwiseAligner {

    private SubstitutionMatrix substitutionMatrix;

    private FMatrix fMatrix;

    private float gapPenalty = -5.0f;

    public NWAligner(String seq1, String seq2) {
        super(seq1, seq2);

        this.substitutionMatrix =
                new DNAMatrix(5.0f, -4.0f);
    }

    public NWAligner(
            String seq1,
            String seq2,
            SubstitutionMatrix substitutionMatrix) {

        super(seq1, seq2);

        this.substitutionMatrix = substitutionMatrix;
    }

    public void setSubstitutionMatrix(
            SubstitutionMatrix substitutionMatrix) {

        this.substitutionMatrix = substitutionMatrix;
    }

    public void setGapPenalty(float gapPenalty) {
        if (gapPenalty > 0) {
            throw new IllegalArgumentException(
                    "Gap penalty must be negative");
        }

        this.gapPenalty = gapPenalty;
    }

    @Override
    public MSA align() {

        fMatrix = new FMatrix(
                substitutionMatrix,
                gapPenalty
        );

        // Calculate scores.
        fMatrix.calculate(seq1, seq2);

        StringBuilder aligned1 = new StringBuilder();
        StringBuilder aligned2 = new StringBuilder();

        int i = seq1.length();
        int j = seq2.length();

        // Traceback.
        while (i > 0 && j > 0) {

            float score = fMatrix.getFValue(i, j);

            float scoreDiag =
                    fMatrix.getFValue(i - 1, j - 1);

            float scoreLeft =
                    fMatrix.getFValue(i - 1, j);

            float scoreUp =
                    fMatrix.getFValue(i, j - 1);

            float diagonalScore =
                    scoreDiag +
                            substitutionMatrix.getScore(
                                    seq1.charAt(i - 1),
                                    seq2.charAt(j - 1)
                            );

            float deletionScore =
                    scoreLeft + gapPenalty;

            float insertionScore =
                    scoreUp + gapPenalty;

            if (score == diagonalScore) {

                aligned1.append(seq1.charAt(i - 1));
                aligned2.append(seq2.charAt(j - 1));

                i--;
                j--;

            } else if (score == deletionScore) {

                aligned1.append(seq1.charAt(i - 1));
                aligned2.append('-');

                i--;

            } else if (score == insertionScore) {

                aligned1.append('-');
                aligned2.append(seq2.charAt(j - 1));

                j--;

            } else {
                throw new IllegalStateException(
                        "Invalid traceback at " + i + "," + j);
            }
        }

        // Remaining characters in sequence 1.
        while (i > 0) {

            aligned1.append(seq1.charAt(i - 1));
            aligned2.append('-');

            i--;
        }

        // Remaining characters in sequence 2.
        while (j > 0) {

            aligned1.append('-');
            aligned2.append(seq2.charAt(j - 1));

            j--;
        }

        String result1 =
                aligned1.reverse().toString();

        String result2 =
                aligned2.reverse().toString();

        MSA msa = new MSA("NWAligner");

        msa.addRow("seq1", result1);
        msa.addRow("seq2", result2);

        return msa;
    }

    public float getAlignmentScore() {
        if (fMatrix == null) {
            throw new IllegalStateException(
                    "Run align() before requesting the score");
        }

        return fMatrix.getAlignmentScore();
    }
}