package com.bio.sequencing.corelibs.U2Algorithm.util_msa_distance;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MsaDistanceAlgorithmRegistry {

    private final Map<String, MsaDistanceAlgorithm>
            algorithms = new ConcurrentHashMap<>();

    public void register(
            MsaDistanceAlgorithm algorithm) {

        if (algorithm == null) {
            throw new IllegalArgumentException(
                    "Algorithm cannot be null");
        }

        algorithms.put(
                algorithm.getId(),
                algorithm
        );
    }

    public MsaDistanceAlgorithm getAlgorithm(String id) {

        MsaDistanceAlgorithm algorithm =
                algorithms.get(id);

        if (algorithm == null) {
            throw new IllegalArgumentException(
                    "Unknown distance algorithm: " + id);
        }

        return algorithm;
    }

    public Collection<MsaDistanceAlgorithm> getAlgorithms() {
        return java.util.List.copyOf(
                algorithms.values());
    }

    public boolean contains(String id) {
        return algorithms.containsKey(id);
    }

    public void unregister(String id) {
        algorithms.remove(id);
    }

    public static MsaDistanceAlgorithmRegistry createDefault() {

        MsaDistanceAlgorithmRegistry registry =
                new MsaDistanceAlgorithmRegistry();

        registry.register(
                new MsaDistanceAlgorithmHamming());

        registry.register(
                new MsaDistanceAlgorithmHammingRevCompl());

        registry.register(
                new MsaDistanceAlgorithmSimilarity());

        return registry;
    }
}