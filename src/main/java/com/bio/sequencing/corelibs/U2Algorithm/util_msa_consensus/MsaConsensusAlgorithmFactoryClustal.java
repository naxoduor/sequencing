package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

public class MsaConsensusAlgorithmFactoryClustal
        implements MsaConsensusAlgorithmFactory {

    public static final String ID = "clustal";

    public static final String NAME = "Clustal";

    public static final String DESCRIPTION =
            "Calculates multiple sequence alignment consensus "
                    + "using Clustal conservation rules.";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public MsaConsensusAlgorithm createAlgorithm() {
        return new MsaConsensusAlgorithmClustal();
    }
}