package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus.AssemblyConsensusAlgorithmRegistry;

public final class BuiltInConsensusAlgorithms {

    private BuiltInConsensusAlgorithms() {
    }

    public static void registerAll() {

        MsaConsensusAlgorithmRegistry registry =
                MsaConsensusAlgorithmRegistry.getInstance();

        registry.registerFactory(
                new AssemblyConsensusAlgorithmRegistry.MsaConsensusAlgorithmFactoryDefault());

        registry.registerFactory(
                new MsaConsensusAlgorithmFactoryStrict());

        registry.registerFactory(
                new MsaConsensusAlgorithmFactoryClustal());

        registry.registerFactory(
                new MsaConsensusAlgorithmFactoryLevitsky());
    }
}