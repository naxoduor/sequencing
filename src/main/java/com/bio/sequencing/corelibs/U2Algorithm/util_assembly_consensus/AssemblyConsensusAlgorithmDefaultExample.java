package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

import java.util.List;

public class AssemblyConsensusAlgorithmDefaultExample {
    public static void main(String[] args){
        List<AssemblyRead> reads = List.of(
                new AssemblyRead("Read1", 0, "ATCG"),
                new AssemblyRead("Read2", 0, "ATGG"),
                new AssemblyRead("Read3", 0, "ATCG")
        );

        AssemblyConsensusAlgorithm algorithm =
                new AssemblyConsensusAlgorithmDefault();

        String consensus = algorithm.calculateConsensus(
                reads,
                0,
                4
        );

        System.out.println(consensus);
    }
}
