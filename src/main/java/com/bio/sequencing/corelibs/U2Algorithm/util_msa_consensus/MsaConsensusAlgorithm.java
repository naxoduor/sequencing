package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;

public abstract class MsaConsensusAlgorithm {

    private final String id;
    private final String name;

    protected MsaConsensusAlgorithm(
            String id,
            String name) {

        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public abstract char calculateConsensus(
            MSA msa,
            int column,
            double threshold
    );

    public abstract String calculateConsensus(
            MSA msa,
            double threshold
    );

    public char getConsensusChar(MSA msa, int column) {
        return 0;
    }
}