package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;


public class NWAlignerExample {

    public static void main(String[] args) {

        String sequence1 = "ATGCT";
        String sequence2 = "AGCT";

        NWAligner aligner =
                new NWAligner(sequence1, sequence2);

        aligner.setGapPenalty(-5);

        MSA msa = aligner.align();

        for (MSARow row : msa.getRows()) {
            System.out.println(
                    row.getName() + ": " + row.getSequence()
            );
        }

        System.out.println(
                "Alignment score: " +
                        aligner.getAlignmentScore()
        );
    }
}