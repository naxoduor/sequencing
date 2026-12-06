package com.bio.sequencing.corelibs.U2Core.models;

import java.util.*;
import java.util.stream.Collectors;

public final class U2RegionUtils {

    private U2RegionUtils() {}

    /**
     * Sort regions by their starting positions.
     */
    public static List<U2Region> sort(
            Collection<U2Region> regions) {

        return regions.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Merge overlapping or adjacent regions.
     */
    public static List<U2Region> merge(
            Collection<U2Region> regions) {

        if (regions.isEmpty()) {
            return new ArrayList<>();
        }

        List<U2Region> sorted = sort(regions);
        List<U2Region> result = new ArrayList<>();

        U2Region current = sorted.get(0);

        for (int i = 1; i < sorted.size(); i++) {
            U2Region next = sorted.get(i);

            if (current.intersects(next) ||
                    current.isAdjacent(next)) {

                current = current.merge(next);

            } else {
                result.add(current);
                current = next;
            }
        }

        result.add(current);

        return result;
    }

    /**
     * Calculate total covered length without double counting.
     */
    public static long totalCoveredLength(
            Collection<U2Region> regions) {

        return merge(regions).stream()
                .mapToLong(U2Region::getLength)
                .sum();
    }

    /**
     * Find regions overlapping a target region.
     */
    public static List<U2Region> findOverlapping(
            Collection<U2Region> regions,
            U2Region target) {

        return regions.stream()
                .filter(region -> region.intersects(target))
                .collect(Collectors.toList());
    }

    /**
     * Return regions not overlapping the target.
     */
    public static List<U2Region> findNonOverlapping(
            Collection<U2Region> regions,
            U2Region target) {

        return regions.stream()
                .filter(region -> !region.intersects(target))
                .collect(Collectors.toList());
    }

    /**
     * Subtract one region from another.
     */
    public static List<U2Region> subtract(
            U2Region source,
            U2Region excluded) {

        if (!source.intersects(excluded)) {
            return List.of(source);
        }

        U2Region intersection = source.intersection(excluded);

        List<U2Region> result = new ArrayList<>();

        if (intersection.getStart() > source.getStart()) {
            result.add(new U2Region(
                    source.getStart(),
                    intersection.getStart() - source.getStart()));
        }

        if (intersection.getEndPos() < source.getEndPos()) {
            result.add(new U2Region(
                    intersection.getEndPos(),
                    source.getEndPos() - intersection.getEndPos()));
        }

        return result;
    }
}