package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

public class AssemblyConsensusAlgorithmFactorySamtools
        implements AssemblyConsensusAlgorithmFactory {

    public static final String ID =
            "samtools";

    public static final String NAME =
            "SAMtools";

    public static final String DESCRIPTION =
            "SAMtools Text Alignment Viewer consensus algorithm";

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
    public AssemblyConsensusAlgorithm createAlgorithm() {

        return new AssemblyConsensusAlgorithmSamtools();
    }
}