package com.bio.sequencing.corelibs.U2Algorithm.util_assembly_consensus;

public class AssemblyRead {

    private final String name;
    private final long start;
    private final String sequence;
    private final byte[] qualities;

    public AssemblyRead(
            String name,
            long start,
            String sequence,
            byte[] qualities) {

        if (start < 0) {
            throw new IllegalArgumentException(
                    "Start position cannot be negative");
        }

        this.name = name;
        this.start = start;
        this.sequence = sequence.toUpperCase();
        this.qualities = qualities.clone();
    }

    public String getName() {
        return name;
    }

    public long getStart() {
        return start;
    }

    public String getSequence() {
        return sequence;
    }

    public long getEnd() {
        return start + sequence.length();
    }

    public char getBaseAt(long referencePosition) {

        long index = referencePosition - start;

        if (index < 0 || index >= sequence.length()) {
            return '\0';
        }

        return sequence.charAt((int) index);
    }

    public int getQualityAt(long position) {
        long index = position - start;

        if (index < 0 || index >= qualities.length) {
            return -1;
        }

        return Byte.toUnsignedInt(
                qualities[(int) index]);
    }

}