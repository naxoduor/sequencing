package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

public interface AssemblyConsensusAlgorithm {

    String getName();

    char calculateConsensus(
            java.util.List<AssemblyRead> reads,
            long referencePosition);

    String calculateConsensus(
            java.util.List<AssemblyRead> reads,
            long start,
            long end);
}