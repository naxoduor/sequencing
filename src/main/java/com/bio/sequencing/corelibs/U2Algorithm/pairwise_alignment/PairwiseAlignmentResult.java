package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;

public class PairwiseAlignmentResult {

    private final MSA msa;
    private final float score;

    public PairwiseAlignmentResult(
            MSA msa,
            float score) {

        this.msa = msa;
        this.score = score;
    }

    public MSA getMsa() {
        return msa;
    }

    public float getScore() {
        return score;
    }
}