package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

import java.util.*;

public class AssemblyConsensusAlgorithmSamtools
        implements AssemblyConsensusAlgorithm {

    private static final char[] BASES = {'A', 'C', 'G', 'T'};

    private final double posteriorThreshold;
    private final int minimumBaseQuality;
    private final int minimumCoverage;

    private static final Map<Character, Set<Character>> IUPAC =
            createIupacMap();

    public AssemblyConsensusAlgorithmSamtools() {
        this(0.90, 0, 1);
    }

    public AssemblyConsensusAlgorithmSamtools(
            double posteriorThreshold,
            int minimumBaseQuality,
            int minimumCoverage) {

        if (posteriorThreshold <= 0 ||
                posteriorThreshold > 1) {
            throw new IllegalArgumentException(
                    "Posterior threshold must be in (0, 1]");
        }

        this.posteriorThreshold = posteriorThreshold;
        this.minimumBaseQuality = minimumBaseQuality;
        this.minimumCoverage = minimumCoverage;
    }

    @Override
    public String getName() {
        return "SAMtools";
    }

    @Override
    public char calculateConsensus(
            List<AssemblyRead> reads,
            long position) {

        double[] logLikelihood = {
                0.0, 0.0, 0.0, 0.0
        };

        int coverage = 0;

        for (AssemblyRead read : reads) {

            char observed = Character.toUpperCase(
                    read.getBaseAt(position));

            int quality = read.getQualityAt(position);

            if (observed == '\0' ||
                    observed == '-' ||
                    quality < minimumBaseQuality) {
                continue;
            }

            Set<Character> observedBases =
                    IUPAC.get(observed);

            if (observedBases == null ||
                    observedBases.isEmpty()) {
                continue;
            }

            double errorProbability =
                    Math.pow(10.0, -quality / 10.0);

            errorProbability = Math.min(
                    0.75,
                    Math.max(1e-10, errorProbability));

            for (int i = 0; i < BASES.length; i++) {

                char trueBase = BASES[i];

                double likelihood = 0.0;

                for (char possibleObserved : observedBases) {

                    if (possibleObserved == trueBase) {
                        likelihood += 1.0 - errorProbability;
                    } else {
                        likelihood += errorProbability / 3.0;
                    }
                }

                logLikelihood[i] += Math.log(
                        Math.max(likelihood, 1e-300));
            }

            coverage++;
        }

        if (coverage < minimumCoverage) {
            return 'N';
        }

        return calculatePosteriorConsensus(logLikelihood);
    }

    private char calculatePosteriorConsensus(
            double[] logLikelihood) {

        // Uniform prior for A, C, G and T.
        // Normalize using the log-sum-exp technique.

        double max = Arrays.stream(logLikelihood)
                .max()
                .orElse(0.0);

        double[] posterior = new double[4];

        double total = 0.0;

        for (int i = 0; i < 4; i++) {

            posterior[i] = Math.exp(
                    logLikelihood[i] - max);

            total += posterior[i];
        }

        for (int i = 0; i < 4; i++) {
            posterior[i] /= total;
        }

        Integer[] order = {0, 1, 2, 3};

        Arrays.sort(order, (a, b) ->
                Double.compare(
                        posterior[b],
                        posterior[a]));

        // Select the smallest set of nucleotides
        // whose combined posterior reaches the threshold.

        double cumulative = 0.0;

        StringBuilder selected = new StringBuilder();

        for (int index : order) {

            selected.append(BASES[index]);

            cumulative += posterior[index];

            if (cumulative >= posteriorThreshold) {
                break;
            }
        }

        return getIupacCode(selected.toString());
    }

    @Override
    public String calculateConsensus(
            List<AssemblyRead> reads,
            long start,
            long end) {

        if (start < 0 || end < start) {
            throw new IllegalArgumentException(
                    "Invalid consensus region");
        }

        StringBuilder result = new StringBuilder();

        for (long position = start;
             position < end;
             position++) {

            result.append(
                    calculateConsensus(reads, position));
        }

        return result.toString();
    }

    private char getIupacCode(String bases) {

        Set<Character> selected = new HashSet<>();

        for (char base : bases.toCharArray()) {
            selected.add(base);
        }

        for (Map.Entry<Character, Set<Character>> entry
                : IUPAC.entrySet()) {

            if (entry.getValue().equals(selected)) {
                return entry.getKey();
            }
        }

        return 'N';
    }

    private static Map<Character, Set<Character>>
    createIupacMap() {

        Map<Character, Set<Character>> map =
                new HashMap<>();

        add(map, 'A', "A");
        add(map, 'C', "C");
        add(map, 'G', "G");
        add(map, 'T', "T");

        add(map, 'R', "AG");
        add(map, 'Y', "CT");
        add(map, 'S', "GC");
        add(map, 'W', "AT");
        add(map, 'K', "GT");
        add(map, 'M', "AC");

        add(map, 'B', "CGT");
        add(map, 'D', "AGT");
        add(map, 'H', "ACT");
        add(map, 'V', "ACG");

        add(map, 'N', "ACGT");

        return Collections.unmodifiableMap(map);
    }

    private static void add(
            Map<Character, Set<Character>> map,
            char code,
            String bases) {

        Set<Character> set = new HashSet<>();

        for (char base : bases.toCharArray()) {
            set.add(base);
        }

        map.put(code, Collections.unmodifiableSet(set));
    }
}