package com.bio.sequencing.corelibs.U2Core.primer;

public final class PrimerUtils {

    private PrimerUtils() {}

    public static String complement(String sequence) {

        StringBuilder result = new StringBuilder();

        for (char base : sequence.toUpperCase().toCharArray()) {
            result.append(switch (base) {
                case 'A' -> 'T';
                case 'T' -> 'A';
                case 'G' -> 'C';
                case 'C' -> 'G';
                default -> throw new IllegalArgumentException(
                        "Unsupported nucleotide: " + base);
            });
        }

        return result.toString();
    }

    public static String reverseComplement(String sequence) {
        return new StringBuilder(complement(sequence))
                .reverse()
                .toString();
    }

    public static double calculateGcContent(String sequence) {

        if (sequence.isEmpty()) {
            return 0;
        }

        long gc = sequence.chars()
                .map(Character::toUpperCase)
                .filter(c -> c == 'G' || c == 'C')
                .count();

        return gc * 100.0 / sequence.length();
    }

    public static int countBase(String sequence, char base) {

        return (int) sequence.chars()
                .map(Character::toUpperCase)
                .filter(c -> c == Character.toUpperCase(base))
                .count();
    }

    public static double calculateWallaceTm(String sequence) {

        int at = countBase(sequence, 'A')
                + countBase(sequence, 'T');

        int gc = countBase(sequence, 'G')
                + countBase(sequence, 'C');

        return 2.0 * at + 4.0 * gc;
    }
}