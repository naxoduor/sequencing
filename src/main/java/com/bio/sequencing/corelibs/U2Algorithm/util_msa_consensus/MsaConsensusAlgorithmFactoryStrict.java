package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

public class MsaConsensusAlgorithmFactoryStrict
        implements MsaConsensusAlgorithmFactory {

    public static final String ID = "strict";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "Strict";
    }

    @Override
    public String getDescription() {
        return "Calculates consensus using strict agreement "
                + "between aligned sequences.";
    }

    @Override
    public MsaConsensusAlgorithm createAlgorithm() {
        return new MsaConsensusAlgorithmStrict();
    }
}