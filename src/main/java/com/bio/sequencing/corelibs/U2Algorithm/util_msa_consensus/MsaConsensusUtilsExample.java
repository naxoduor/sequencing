package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

public class MsaConsensusUtilsExample {
    public static void main(String[] args){
        MSA msa = new MSA();

        msa.addRow(new MSARow("Sequence1", "ATGCA"));
        msa.addRow(new MSARow("Sequence2", "ATGCA"));
        msa.addRow(new MSARow("Sequence3", "ATGGA"));

        MsaConsensusAlgorithmStrict algorithm =
                new MsaConsensusAlgorithmStrict();



        StringBuilder consensus = new StringBuilder();

        MsaConsensusUtils.updateConsensus(
                msa,
                consensus,
                algorithm
        );

        System.out.println(consensus);
    }
}
