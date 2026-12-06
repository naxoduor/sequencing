package com.bio.sequencing.corelibs.U2Core.annotation;


import com.bio.sequencing.corelibs.U2Core.models.U2Region;

import java.util.*;

public class U2Location {

    private final List<U2Region> regions = new ArrayList<>();
    private U2Strand strand;

    public U2Location() {
        this(U2Strand.UNKNOWN);
    }

    public U2Location(U2Strand strand) {
        this.strand = Objects.requireNonNull(strand);
    }

    public U2Location(
            List<U2Region> regions,
            U2Strand strand) {

        this(strand);

        if (regions != null) {
            regions.forEach(this::addRegion);
        }
    }

    public List<U2Region> getRegions() {
        return Collections.unmodifiableList(regions);
    }

    public void addRegion(U2Region region) {
        regions.add(Objects.requireNonNull(region));
    }

    public U2Region getRegion(int index) {
        return regions.get(index);
    }

    public U2Region removeRegion(int index) {
        return regions.remove(index);
    }

    public int getRegionCount() {
        return regions.size();
    }

    public U2Strand getStrand() {
        return strand;
    }

    public void setStrand(U2Strand strand) {
        this.strand = Objects.requireNonNull(strand);
    }

    public long getTotalLength() {
        return regions.stream()
                .mapToLong(U2Region::getLength)
                .sum();
    }

    public long getStart() {
        return regions.stream()
                .mapToLong(U2Region::getStart)
                .min()
                .orElse(0);
    }

    public long getEnd() {
        return regions.stream()
                .mapToLong(U2Region::getEndPos)
                .max()
                .orElse(0);
    }

    public U2Location copy() {
        return new U2Location(
                new ArrayList<>(regions),
                strand);
    }
}