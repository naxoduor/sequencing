package com.bio.sequencing.corelibs.U2Core.datatype.msa;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a Multiple Sequence Alignment (MSA).
 *
 * All sequences in an alignment must have equal lengths.
 */
public class MSA {

    private String name;
    private String alphabet;
    private final List<MSARow> rows;

    public MSA() {
        this("Untitled Alignment", "DNA");
    }

    public MSA(String name, String alphabet) {
        this.name = Objects.requireNonNull(name);
        this.alphabet = Objects.requireNonNull(alphabet);
        this.rows = new ArrayList<>();
    }

    public MSA(String name, String alphabet, List<MSARow> rows) {
        this(name, alphabet);
        if (rows != null) {
            rows.forEach(this::addRow);
        }
    }


    // Metadata

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public String getAlphabet() {
        return alphabet;
    }

    public void setAlphabet(String alphabet) {
        this.alphabet = Objects.requireNonNull(alphabet);
    }

    // Alignment properties

    public int getRowCount() {
        return rows.size();
    }

    public int getSequenceCount() {
        return rows.size();
    }

    public int getLength() {
        return rows.isEmpty() ? 0 : rows.get(0).getLength();
    }

    public boolean isEmpty() {
        return rows.isEmpty();
    }

    public List<MSARow> getRows() {
        return Collections.unmodifiableList(rows);
    }

    public MSARow getRow(int index) {
        return rows.get(index);
    }

    public MSARow getRow(String name) {
        return rows.stream()
                .filter(row -> row.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    // Adding sequences

    public void addRow(MSARow row) {
        Objects.requireNonNull(row);

        if (!rows.isEmpty() &&
                row.getLength() != getLength()) {
            throw new IllegalArgumentException(
                    "All aligned sequences must have equal lengths");
        }

        rows.add(row);
    }

    public void addSequence(String name, String sequence) {
        addRow(new MSARow(name, sequence));
    }

    public void insertRow(int index, MSARow row) {
        Objects.requireNonNull(row);

        if (!rows.isEmpty() &&
                row.getLength() != getLength()) {
            throw new IllegalArgumentException(
                    "Sequence length does not match alignment length");
        }

        rows.add(index, row);
    }

    // Removing sequences

    public MSARow removeRow(int index) {
        return rows.remove(index);
    }

    public boolean removeRow(String name) {
        return rows.removeIf(row ->
                row.getName().equals(name));
    }

    public void clear() {
        rows.clear();
    }

    // Sequence manipulation

    public void renameRow(int index, String newName) {
        rows.get(index).setName(newName);
    }

    public void setRowSequence(int index, String sequence) {
        if (!rows.isEmpty() &&
                sequence.length() != getLength()) {
            throw new IllegalArgumentException(
                    "Sequence length does not match alignment");
        }

        rows.get(index).setSequence(sequence);
    }

    public void insertGap(int rowIndex, int position) {
        MSARow row = rows.get(rowIndex);
        row.insertGap(position);
    }

    public void insertGapColumn(int position) {
        for (MSARow row : rows) {
            row.insertGap(position);
        }
    }

    public void removeGapColumn(int position) {
        for (MSARow row : rows) {
            row.removePosition(position);
        }
    }

    // Alignment analysis

    public int getGapCount() {
        return rows.stream()
                .mapToInt(MSARow::getGapCount)
                .sum();
    }

    public int getUngappedLength(int rowIndex) {
        return rows.get(rowIndex).getUngappedLength();
    }

    public boolean hasGaps() {
        return rows.stream().anyMatch(MSARow::hasGaps);
    }

    public boolean isAligned() {
        if (rows.isEmpty()) {
            return true;
        }

        int length = getLength();

        return rows.stream()
                .allMatch(row -> row.getLength() == length);
    }

    public char getCharacterAt(int rowIndex, int column) {
        return rows.get(rowIndex).charAt(column);
    }

    public List<Character> getColumn(int column) {
        return rows.stream()
                .map(row -> row.charAt(column))
                .collect(Collectors.toList());
    }

    public String getConsensusSequence() {
        StringBuilder consensus = new StringBuilder();

        for (int col = 0; col < getLength(); col++) {
            Map<Character, Long> counts =
                    new LinkedHashMap<>();

            for (MSARow row : rows) {
                char c = Character.toUpperCase(
                        row.charAt(col));

                if (c != '-') {
                    counts.merge(c, 1L, Long::sum);
                }
            }

            char mostFrequent = counts.entrySet()
                    .stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse('-');

            consensus.append(mostFrequent);
        }

        return consensus.toString();
    }

    // Copy

    public MSA copy() {
        List<MSARow> copiedRows = rows.stream()
                .map(MSARow::copy)
                .collect(Collectors.toCollection(ArrayList::new));

        return new MSA(name, alphabet, copiedRows);
    }


    public synchronized void replaceWith(MSA other) {

        if (other == null) {
            throw new IllegalArgumentException(
                    "Alignment cannot be null");
        }

        rows.clear();

        for (MSARow row : other.getRows()) {
            rows.add(row.copy());
        }

        name = other.getName();
        alphabet = other.getAlphabet();
    }


    @Override
    public String toString() {
        return "MSA{" +
                "name='" + name + '\'' +
                ", alphabet='" + alphabet + '\'' +
                ", rows=" + rows.size() +
                ", length=" + getLength() +
                '}';
    }
}