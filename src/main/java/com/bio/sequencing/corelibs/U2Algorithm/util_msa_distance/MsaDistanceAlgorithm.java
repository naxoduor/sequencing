package com.bio.sequencing.corelibs.U2Algorithm.util_msa_distance;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

public abstract class MsaDistanceAlgorithm {

    private final String id;
    private final String name;

    protected MsaDistanceAlgorithm(
            String id,
            String name) {

        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Calculates distance between two aligned sequences.
     */
    public abstract double calculateDistance(
            String sequence1,
            String sequence2,
            boolean excludeGaps
    );

    /**
     * Calculates distance between two MSA rows.
     */
    public double calculateDistance(
            MSARow row1,
            MSARow row2,
            boolean excludeGaps) {

        return calculateDistance(
                row1.getSequence(),
                row2.getSequence(),
                excludeGaps
        );
    }
}