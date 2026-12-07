package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

public class PairwiseAlignmentSettings {

    private float gapPenalty = -5.0f;

    private SubstitutionMatrix substitutionMatrix =
            new DNAMatrix(5.0f, -4.0f);

    public float getGapPenalty() {
        return gapPenalty;
    }

    public void setGapPenalty(float gapPenalty) {
        if (gapPenalty > 0) {
            throw new IllegalArgumentException(
                    "Gap penalty must be negative");
        }
        this.gapPenalty = gapPenalty;
    }

    public SubstitutionMatrix getSubstitutionMatrix() {
        return substitutionMatrix;
    }

    public void setSubstitutionMatrix(
            SubstitutionMatrix substitutionMatrix) {
        this.substitutionMatrix = substitutionMatrix;
    }
}