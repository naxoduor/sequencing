package com.bio.sequencing.corelibs.U2Core.models;

import java.util.Objects;

/**
 * Represents a contiguous region in a biological sequence.
 *
 * Coordinates are zero-based and end-exclusive.
 *
 * Example:
 * U2Region(10, 20) represents [10, 30).
 */
public final class U2Region implements Comparable<U2Region> {

    public static final U2Region EMPTY = new U2Region(0, 0);

    private final long start;
    private final long length;

    public U2Region(long start, long length) {
        if (start < 0) {
            throw new IllegalArgumentException(
                    "Region start cannot be negative");
        }

        if (length < 0) {
            throw new IllegalArgumentException(
                    "Region length cannot be negative");
        }

        if (start > Long.MAX_VALUE - length) {
            throw new IllegalArgumentException(
                    "Region end exceeds maximum coordinate");
        }

        this.start = start;
        this.length = length;
    }

    // Basic properties

    public long getStartPos() {
        return start;
    }

    public long getStart() {
        return start;
    }

    public long getLength() {
        return length;
    }

    public long getEndPos() {
        return start + length;
    }

    public boolean isEmpty() {
        return length == 0;
    }

    public long getCenter() {
        return start + length / 2;
    }

    // Position checks

    public boolean contains(long position) {
        return position >= start &&
                position < getEndPos();
    }

    public boolean contains(U2Region other) {
        Objects.requireNonNull(other);

        return other.start >= start &&
                other.getEndPos() <= getEndPos();
    }

    public boolean intersects(U2Region other) {
        Objects.requireNonNull(other);

        return start < other.getEndPos() &&
                other.start < getEndPos();
    }

    public boolean isAdjacent(U2Region other) {
        Objects.requireNonNull(other);

        return getEndPos() == other.start ||
                other.getEndPos() == start;
    }

    // Region operations

    public U2Region intersection(U2Region other) {
        Objects.requireNonNull(other);

        long newStart = Math.max(start, other.start);
        long newEnd = Math.min(getEndPos(), other.getEndPos());

        if (newStart >= newEnd) {
            return new U2Region(newStart, 0);
        }

        return new U2Region(newStart, newEnd - newStart);
    }

    public U2Region union(U2Region other) {
        Objects.requireNonNull(other);

        if (!intersects(other) && !isAdjacent(other)) {
            throw new IllegalArgumentException(
                    "Cannot union disjoint regions");
        }

        long newStart = Math.min(start, other.start);
        long newEnd = Math.max(getEndPos(), other.getEndPos());

        return new U2Region(newStart, newEnd - newStart);
    }

    public U2Region merge(U2Region other) {
        Objects.requireNonNull(other);

        long newStart = Math.min(start, other.start);
        long newEnd = Math.max(getEndPos(), other.getEndPos());

        return new U2Region(newStart, newEnd - newStart);
    }

    // Transformations

    public U2Region shift(long offset) {
        long newStart = Math.addExact(start, offset);

        return new U2Region(newStart, length);
    }

    public U2Region expand(long left, long right) {
        if (left < 0 || right < 0) {
            throw new IllegalArgumentException(
                    "Expansion values cannot be negative");
        }

        if (left > start) {
            throw new IllegalArgumentException(
                    "Expansion exceeds coordinate zero");
        }

        long newStart = start - left;
        long newLength = Math.addExact(
                length, Math.addExact(left, right));

        return new U2Region(newStart, newLength);
    }

    public U2Region shrink(long left, long right) {
        if (left < 0 || right < 0 ||
                left + right > length) {
            throw new IllegalArgumentException(
                    "Invalid shrink operation");
        }

        return new U2Region(
                start + left,
                length - left - right);
    }

    public U2Region translate(long offset) {
        return shift(offset);
    }

    // Clipping

    public U2Region intersectWith(U2Region other) {
        return intersection(other);
    }

    public U2Region clamp(long sequenceLength) {
        if (sequenceLength < 0) {
            throw new IllegalArgumentException(
                    "Invalid sequence length");
        }

        long newStart = Math.min(start, sequenceLength);
        long newEnd = Math.min(getEndPos(), sequenceLength);

        return new U2Region(
                newStart,
                newEnd - newStart);
    }

    // Comparison

    @Override
    public int compareTo(U2Region other) {
        int result = Long.compare(start, other.start);

        if (result != 0) {
            return result;
        }

        return Long.compare(length, other.length);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof U2Region other)) {
            return false;
        }

        return start == other.start &&
                length == other.length;
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, length);
    }

    @Override
    public String toString() {
        return "U2Region{" +
                "start=" + start +
                ", length=" + length +
                ", end=" + getEndPos() +
                '}';
    }
}