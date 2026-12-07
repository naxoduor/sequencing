package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

public class MsaConsensusAlgorithmDefaultExample {
    public static void main(String[] args){
        MSA msa = new MSA();

        msa.addRow(new MSARow("Sequence1", "ATGCA"));
        msa.addRow(new MSARow("Sequence2", "ATGGA"));
        msa.addRow(new MSARow("Sequence3", "ATGTA"));

        MsaConsensusAlgorithmDefault algorithm =
                new MsaConsensusAlgorithmDefault();

        algorithm.setThreshold(100);

        String consensus = algorithm.calculateConsensus(msa);

        System.out.println(consensus);
    }
}
