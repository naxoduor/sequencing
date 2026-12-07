package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

public class ClustalConsensusExample {

    public static void main(String[] args) {

        MSA msa = new MSA("Protein alignment","");

        msa.addRow(new MSARow("seq1", "ATGCA"));
        msa.addRow(new MSARow("seq2", "ATGGA"));
        msa.addRow(new MSARow("seq3", "ATGTA"));

        MsaConsensusAlgorithmClustal algorithm =
                new MsaConsensusAlgorithmClustal();

        String consensus =
                algorithm.calculateConsensus(msa, 100);

        System.out.println(consensus);
    }
}