package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

public interface MsaConsensusAlgorithmFactory {

    /**
     * Unique algorithm identifier.
     */
    String getId();

    /**
     * Display name in the MSA editor.
     */
    String getName();

    /**
     * Algorithm description.
     */
    String getDescription();

    /**
     * Creates a new consensus algorithm.
     */
    MsaConsensusAlgorithm createAlgorithm();
}