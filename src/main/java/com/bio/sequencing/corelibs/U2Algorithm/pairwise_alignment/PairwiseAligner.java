package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;

public abstract class PairwiseAligner {

    protected String seq1;
    protected String seq2;

    protected PairwiseAligner(String seq1, String seq2) {
        setSeqs(seq1, seq2);
    }

    public void setSeq1(String seq1) {
        this.seq1 = validate(seq1);
    }

    public void setSeq2(String seq2) {
        this.seq2 = validate(seq2);
    }

    public void setSeqs(String seq1, String seq2) {
        this.seq1 = validate(seq1);
        this.seq2 = validate(seq2);
    }

    protected String validate(String sequence) {
        if (sequence == null || sequence.isEmpty()) {
            throw new IllegalArgumentException(
                    "Sequence cannot be null or empty");
        }

        return sequence.toUpperCase();
    }

    public abstract MSA align();
}