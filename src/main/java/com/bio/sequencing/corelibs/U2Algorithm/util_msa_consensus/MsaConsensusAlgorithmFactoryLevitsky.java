package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

public class MsaConsensusAlgorithmFactoryLevitsky
        implements MsaConsensusAlgorithmFactory {

    public static final String ID = "levitsky";

    public static final String NAME = "Levitsky";

    public static final String DESCRIPTION =
            "Calculates DNA alignment consensus using "
                    + "global nucleotide frequencies and the "
                    + "extended IUPAC DNA alphabet.";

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
        return new MsaConsensusAlgorithmLevitsky();
    }
}