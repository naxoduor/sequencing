package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

public class MsaConsensusAlgorithmLevitskyExample {

    public static void main(String[] args){
        MSA msa = new MSA();

        msa.addRow(new MSARow("Sequence1", "ATGCA"));
        msa.addRow(new MSARow("Sequence2", "ATGTA"));
        msa.addRow(new MSARow("Sequence3", "ATGGA"));
        msa.addRow(new MSARow("Sequence4", "ATGCA"));

        MsaConsensusAlgorithmLevitsky algorithm =
                new MsaConsensusAlgorithmLevitsky(50);

        String consensus = algorithm.calculateConsensus(msa);

        System.out.println(consensus);
    }
}
