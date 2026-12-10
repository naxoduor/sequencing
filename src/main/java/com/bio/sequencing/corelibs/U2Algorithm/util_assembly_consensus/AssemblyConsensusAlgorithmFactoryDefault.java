package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

public class AssemblyConsensusAlgorithmFactoryDefault
        implements AssemblyConsensusAlgorithmFactory {

    public static final String ID = "default";

    public static final String NAME = "Default";

    public static final String DESCRIPTION =
            "Selects the most frequent nucleotide at each "
                    + "assembly position.";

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
        return new AssemblyConsensusAlgorithmDefault();
    }
}