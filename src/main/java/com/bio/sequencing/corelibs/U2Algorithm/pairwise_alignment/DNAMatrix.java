package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

public class DNAMatrix implements SubstitutionMatrix {

    private final float match;
    private final float mismatch;

    public DNAMatrix(float match, float mismatch) {
        this.match = match;
        this.mismatch = mismatch;
    }

    @Override
    public float getScore(char a, char b) {
        if (a == b) {
            return match;
        }

        return mismatch;
    }

    @Override
    public String getAlphabet() {
        return "ACGTUNRYKMSWBDHV";
    }
}