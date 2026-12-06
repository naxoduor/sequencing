package com.bio.sequencing.corelibs.U2Core.primer;


import com.bio.sequencing.corelibs.U2Core.annotation.U2Strand;
import com.bio.sequencing.corelibs.U2Core.models.U2Region;

import java.util.Objects;

public class PrimerBindingSite {

    private Primer primer;
    private U2Region region;
    private U2Strand strand;

    private int mismatches;

    public PrimerBindingSite(
            Primer primer,
            U2Region region,
            U2Strand strand) {

        this.primer = Objects.requireNonNull(primer);
        this.region = Objects.requireNonNull(region);
        this.strand = Objects.requireNonNull(strand);
    }

    public Primer getPrimer() {
        return primer;
    }

    public U2Region getRegion() {
        return region;
    }

    public U2Strand getStrand() {
        return strand;
    }

    public int getMismatches() {
        return mismatches;
    }

    public void setMismatches(int mismatches) {
        if (mismatches < 0) {
            throw new IllegalArgumentException(
                    "Mismatches cannot be negative");
        }

        this.mismatches = mismatches;
    }

    public boolean isPerfectMatch() {
        return mismatches == 0;
    }
}