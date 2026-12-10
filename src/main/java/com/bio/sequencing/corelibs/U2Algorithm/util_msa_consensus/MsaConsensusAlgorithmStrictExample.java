package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

public class MsaConsensusAlgorithmStrictExample {

    public static void main(String[] args){
        MSA msa = new MSA();

        msa.addRow(new MSARow("Sequence1", "ATGCA"));
        msa.addRow(new MSARow("Sequence2", "ATGCA"));
        msa.addRow(new MSARow("Sequence3", "ATGGA"));
        msa.addRow(new MSARow("Sequence4", "ATGCA"));

        MsaConsensusAlgorithmStrict algorithm =
                new MsaConsensusAlgorithmStrict();

        algorithm.setThreshold(100);

        String consensus = algorithm.calculateConsensus(msa);

        System.out.println(consensus);
    }
}
