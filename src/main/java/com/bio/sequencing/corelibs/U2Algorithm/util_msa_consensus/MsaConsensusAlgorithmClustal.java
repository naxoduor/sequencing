package com.bio.sequencing.corelibs.U2Algorithm.util_msa_consensus;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;

public class MsaConsensusAlgorithmClustal
        extends MsaConsensusAlgorithm {

    public static final char CONSERVED = '*';
    public static final char NOT_CONSERVED = ' ';

    public MsaConsensusAlgorithmClustal() {
        super("clustal", "ClustalW");
    }

    @Override
    public char calculateConsensus(
            MSA msa,
            int column,
            double threshold) {

        if (msa == null) {
            throw new IllegalArgumentException(
                    "MSA cannot be null");
        }

        var rows = msa.getRows();

        if (rows.isEmpty()) {
            return NOT_CONSERVED;
        }

        int length = rows.get(0).getSequence().length();

        if (column < 0 || column >= length) {
            throw new IndexOutOfBoundsException(
                    "Invalid column: " + column);
        }

        char reference = Character.toUpperCase(
                rows.get(0).getSequence().charAt(column));

        for (var row : rows) {

            String sequence = row.getSequence();

            if (sequence.length() != length) {
                throw new IllegalArgumentException(
                        "Invalid MSA: rows have different lengths");
            }

            char current = Character.toUpperCase(
                    sequence.charAt(column));

            if (current != reference) {
                return NOT_CONSERVED;
            }
        }

        return CONSERVED;
    }

    @Override
    public String calculateConsensus(
            MSA msa,
            double threshold) {

        if (msa == null || msa.getRows().isEmpty()) {
            return "";
        }

        int length =
                msa.getRows().get(0).getSequence().length();

        StringBuilder result = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            result.append(
                    calculateConsensus(msa, i, 100.0)
            );
        }

        return result.toString();
    }
}