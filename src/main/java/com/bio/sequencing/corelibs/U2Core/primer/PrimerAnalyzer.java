package com.bio.sequencing.corelibs.U2Core.primer;

public final class PrimerAnalyzer {

    private PrimerAnalyzer() {}

    /**
     * Calculate consecutive identical bases at the 3' end.
     */
    public static int getThreePrimeHomopolymerLength(
            String sequence) {

        if (sequence == null || sequence.isEmpty()) {
            return 0;
        }

        char last = Character.toUpperCase(
                sequence.charAt(sequence.length() - 1));

        int count = 0;

        for (int i = sequence.length() - 1; i >= 0; i--) {
            if (Character.toUpperCase(sequence.charAt(i)) == last) {
                count++;
            } else {
                break;
            }
        }

        return count;
    }

    /**
     * Check for a basic 3' GC clamp.
     */
    public static boolean hasGcClamp(String sequence) {

        if (sequence == null || sequence.isEmpty()) {
            return false;
        }

        char last = Character.toUpperCase(
                sequence.charAt(sequence.length() - 1));

        return last == 'G' || last == 'C';
    }

    /**
     * Count complementary matches between a sequence
     * and its reverse complement at a specified offset.
     */
    public static int calculateSelfComplementarity(
            String sequence) {

        String reverseComplement =
                PrimerUtils.reverseComplement(sequence);

        int best = 0;

        for (int offset = -sequence.length() + 1;
             offset < sequence.length();
             offset++) {

            int matches = 0;

            for (int i = 0; i < sequence.length(); i++) {

                int j = i - offset;

                if (j >= 0 && j < reverseComplement.length()
                        && sequence.charAt(i)
                        == reverseComplement.charAt(j)) {
                    matches++;
                }
            }

            best = Math.max(best, matches);
        }

        return best;
    }
}