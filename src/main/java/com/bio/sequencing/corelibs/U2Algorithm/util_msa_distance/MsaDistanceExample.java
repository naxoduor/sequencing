package com.bio.sequencing.corelibs.U2Algorithm.util_msa_distance;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

public class MsaDistanceExample {

    public static void main(String[] args) {

        MSA msa = new MSA("Example","");

        msa.addRow(new MSARow("Sequence2", "ATGT"));
        msa.addRow(new MSARow("Sequence1", "ATGC"));
        msa.addRow(new MSARow("Sequence3", "ATGA"));

        MsaDistanceAlgorithmRegistry registry =
                MsaDistanceAlgorithmRegistry.createDefault();

        MsaDistanceAlgorithm algorithm =
                registry.getAlgorithm("hamming");

        MsaDistanceTask task =
                new MsaDistanceTask(
                        msa,
                        algorithm,
                        true
                );

//        taskScheduler.schedule(task);

        // In production, wait for task completion
        // using your scheduler's Future or callback.

    }
}