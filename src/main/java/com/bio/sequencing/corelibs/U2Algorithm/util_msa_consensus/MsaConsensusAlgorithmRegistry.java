package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MsaConsensusAlgorithmRegistry {

    private static final MsaConsensusAlgorithmRegistry INSTANCE =
            new MsaConsensusAlgorithmRegistry();

    private final Map<String, MsaConsensusAlgorithmFactory>
            factories = new ConcurrentHashMap<>();

    private MsaConsensusAlgorithmRegistry() {
    }

    public static MsaConsensusAlgorithmRegistry getInstance() {
        return INSTANCE;
    }

    public void registerFactory(
            MsaConsensusAlgorithmFactory factory) {

        Objects.requireNonNull(factory);

        MsaConsensusAlgorithmFactory previous =
                factories.putIfAbsent(
                        factory.getId(), factory);

        if (previous != null) {
            throw new IllegalStateException(
                    "MSA consensus factory already registered: "
                            + factory.getId());
        }
    }

    public MsaConsensusAlgorithmFactory getFactory(String id) {
        return factories.get(id);
    }

    public MsaConsensusAlgorithm createAlgorithm(String id) {

        MsaConsensusAlgorithmFactory factory =
                factories.get(id);

        if (factory == null) {
            throw new IllegalArgumentException(
                    "Unknown MSA consensus algorithm: " + id);
        }

        return factory.createAlgorithm();
    }

    public Collection<MsaConsensusAlgorithmFactory> getFactories() {
        return List.copyOf(factories.values());
    }
}