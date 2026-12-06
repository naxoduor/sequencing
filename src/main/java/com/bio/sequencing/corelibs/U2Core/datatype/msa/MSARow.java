package com.bio.sequencing.corelibs.U2Core.datatype.msa;

import java.util.Objects;

public class MSARow {

    private String name;
    private String sequence;

    public MSARow(String name, String sequence) {
        this.name = Objects.requireNonNull(name);
        this.sequence = Objects.requireNonNull(sequence);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public String getSequence() {
        return sequence;
    }

    public void setSequence(String sequence) {
        this.sequence = Objects.requireNonNull(sequence);
    }

    public int getLength() {
        return sequence.length();
    }

    public char charAt(int position) {
        return sequence.charAt(position);
    }

    public boolean hasGaps() {
        return sequence.indexOf('-') >= 0;
    }

    public int getGapCount() {
        return (int) sequence.chars()
                .filter(c -> c == '-')
                .count();
    }

    public int getUngappedLength() {
        return (int) sequence.chars()
                .filter(c -> c != '-')
                .count();
    }

    public void insertGap(int position) {
        if (position < 0 || position > sequence.length()) {
            throw new IndexOutOfBoundsException(position);
        }

        sequence = sequence.substring(0, position)
                + "-"
                + sequence.substring(position);
    }

    public void removePosition(int position) {
        if (position < 0 || position >= sequence.length()) {
            throw new IndexOutOfBoundsException(position);
        }

        sequence = sequence.substring(0, position)
                + sequence.substring(position + 1);
    }

    public MSARow copy() {
        return new MSARow(name, sequence);
    }

    @Override
    public String toString() {
        return name + ": " + sequence;
    }
}