package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import java.util.Map;
import java.util.Set;

public final class NucleotideAlphabet {

    private NucleotideAlphabet() {}

    private static final Map<Character, Set<Character>>
            IUPAC = Map.ofEntries(

            Map.entry('A', Set.of('A')),
            Map.entry('C', Set.of('C')),
            Map.entry('G', Set.of('G')),
            Map.entry('T', Set.of('T')),

            Map.entry('R', Set.of('A', 'G')),
            Map.entry('Y', Set.of('C', 'T')),
            Map.entry('S', Set.of('G', 'C')),
            Map.entry('W', Set.of('A', 'T')),

            Map.entry('K', Set.of('G', 'T')),
            Map.entry('M', Set.of('A', 'C')),

            Map.entry('B', Set.of('C', 'G', 'T')),
            Map.entry('D', Set.of('A', 'G', 'T')),
            Map.entry('H', Set.of('A', 'C', 'T')),
            Map.entry('V', Set.of('A', 'C', 'G')),

            Map.entry('N', Set.of('A', 'C', 'G', 'T'))
    );

    public static Set<Character> getBases(char symbol) {
        return IUPAC.get(Character.toUpperCase(symbol));
    }

    public static char getCode(Set<Character> bases) {

        for (Map.Entry<Character, Set<Character>> entry
                : IUPAC.entrySet()) {

            if (entry.getValue().equals(bases)) {
                return entry.getKey();
            }
        }

        return 'N';
    }
}