package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

import java.util.List;

public class AssemblyConsensusAlgorithmExample {
    public static void main(String[] args){
        List<AssemblyRead> reads = List.of(

                new AssemblyRead(
                        "Read1", 0, "ATCG",
                        new byte[]{40, 40, 40, 40}
                ),

                new AssemblyRead(
                        "Read2", 0, "ATGG",
                        new byte[]{35, 35, 35, 35}
                ),

                new AssemblyRead(
                        "Read3", 0, "ATCG",
                        new byte[]{10, 10, 10, 10}
                )
        );

        AssemblyConsensusAlgorithm algorithm =
                new AssemblyConsensusAlgorithmSamtools();

        String consensus = algorithm.calculateConsensus(
                reads, 0, 4);

        System.out.println(consensus);
    }
}
