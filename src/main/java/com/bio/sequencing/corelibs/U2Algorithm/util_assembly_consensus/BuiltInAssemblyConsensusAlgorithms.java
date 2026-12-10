package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

public final class BuiltInAssemblyConsensusAlgorithms {

    private BuiltInAssemblyConsensusAlgorithms() {
    }

    public static void registerAll() {

        AssemblyConsensusAlgorithmRegistry registry =
                AssemblyConsensusAlgorithmRegistry.getInstance();

        registry.registerFactory(
                new AssemblyConsensusAlgorithmFactoryDefault());

        registry.registerFactory(
                new AssemblyConsensusAlgorithmFactorySamtools());
    }
}