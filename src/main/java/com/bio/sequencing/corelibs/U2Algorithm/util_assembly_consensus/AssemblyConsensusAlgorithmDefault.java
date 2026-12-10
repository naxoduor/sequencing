package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AssemblyConsensusAlgorithmDefault
        implements AssemblyConsensusAlgorithm {

    private final Random random;

    public AssemblyConsensusAlgorithmDefault() {
        this(new Random());
    }

    public AssemblyConsensusAlgorithmDefault(Random random) {
        this.random = random;
    }

    @Override
    public String getName() {
        return "Default";
    }

    /**
     * Calculates the consensus nucleotide at one
     * reference sequence position.
     */
    @Override
    public synchronized char calculateConsensus(
            List<AssemblyRead> reads,
            long referencePosition) {

        Map<Character, Integer> counts = new HashMap<>();

        for (AssemblyRead read : reads) {

            char base = read.getBaseAt(referencePosition);

            // Read does not cover this position.
            if (base == '\0') {
                continue;
            }

            base = Character.toUpperCase(base);

            // Ignore alignment gaps and unknown bases.
            if (base == '-' || base == 'N') {
                continue;
            }

            counts.merge(base, 1, Integer::sum);
        }

        if (counts.isEmpty()) {
            return 'N';
        }

        // Find the highest nucleotide count.
        int maxCount = 0;

        for (int count : counts.values()) {
            maxCount = Math.max(maxCount, count);
        }

        // Collect nucleotides with the highest count.
        List<Character> candidates = new ArrayList<>();

        for (Map.Entry<Character, Integer> entry
                : counts.entrySet()) {

            if (entry.getValue() == maxCount) {
                candidates.add(entry.getKey());
            }
        }

        // Resolve ties randomly.
        return candidates.get(
                random.nextInt(candidates.size()));
    }

    /**
     * Calculates consensus for a reference region.
     *
     * End coordinate is exclusive.
     */
    @Override
    public synchronized String calculateConsensus(
            List<AssemblyRead> reads,
            long start,
            long end) {

        if (start < 0 || end < start) {
            throw new IllegalArgumentException(
                    "Invalid consensus region");
        }

        StringBuilder consensus = new StringBuilder();

        for (long position = start;
             position < end;
             position++) {

            char base = calculateConsensus(
                    reads,
                    position);

            consensus.append(base);
        }

        return consensus.toString();
    }
}