package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

import com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus.*;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AssemblyConsensusAlgorithmRegistry {

    private static final AssemblyConsensusAlgorithmRegistry INSTANCE =
            new AssemblyConsensusAlgorithmRegistry();

    private final Map<String, AssemblyConsensusAlgorithmFactory>
            factories = new ConcurrentHashMap<>();

    private AssemblyConsensusAlgorithmRegistry() {
    }

    public static AssemblyConsensusAlgorithmRegistry getInstance() {
        return INSTANCE;
    }

    public void registerFactory(
            AssemblyConsensusAlgorithmFactory factory) {

        if (factory == null) {
            throw new IllegalArgumentException(
                    "Factory cannot be null");
        }

        AssemblyConsensusAlgorithmFactory previous =
                factories.putIfAbsent(
                        factory.getId(), factory);

        if (previous != null) {
            throw new IllegalStateException(
                    "Factory already registered: "
                            + factory.getId());
        }
    }

    public AssemblyConsensusAlgorithmFactory
    getFactory(String id) {

        return factories.get(id);
    }

    public AssemblyConsensusAlgorithm createAlgorithm(
            String id) {

        AssemblyConsensusAlgorithmFactory factory =
                factories.get(id);

        if (factory == null) {
            throw new IllegalArgumentException(
                    "Unknown consensus algorithm: " + id);
        }

        return factory.createAlgorithm();
    }

    public Collection<AssemblyConsensusAlgorithmFactory>
    getFactories() {

        return java.util.List.copyOf(
                factories.values());
    }

    public static class MsaConsensusAlgorithmFactoryDefault
            implements MsaConsensusAlgorithmFactory {

        public static final String ID = "default";

        public static final String NAME = "Default";

        public static final String DESCRIPTION =
                "Calculates consensus using the JalView-style "
                        + "frequency-based consensus algorithm.";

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
            return new MsaConsensusAlgorithmDefault();
        }
    }

    public static final class BuiltInConsensusAlgorithms {

        private BuiltInConsensusAlgorithms() {
        }

        public static void registerAll() {

            MsaConsensusAlgorithmRegistry registry =
                    MsaConsensusAlgorithmRegistry.getInstance();

            registry.registerFactory(
                    new MsaConsensusAlgorithmFactoryStrict());

            registry.registerFactory(
                    new MsaConsensusAlgorithmFactoryDefault());

            registry.registerFactory(
                    new MsaConsensusAlgorithmFactoryClustal());

            registry.registerFactory(
                    new MsaConsensusAlgorithmFactoryLevitsky());
        }
    }
}