package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

public interface AssemblyConsensusAlgorithmFactory {

    String getId();

    String getName();

    String getDescription();

    AssemblyConsensusAlgorithm createAlgorithm();
}