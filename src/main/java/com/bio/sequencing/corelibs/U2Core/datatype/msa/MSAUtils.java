package com.bio.sequencing.corelibs.U2Core.datatype.msa;

import java.util.ArrayList;
import java.util.List;

public final class MSAUtils {

    private MSAUtils() {}

    public static String toFasta(MSA msa) {
        StringBuilder result = new StringBuilder();

        for (MSARow row : msa.getRows()) {
            result.append(">")
                    .append(row.getName())
                    .append("\n")
                    .append(row.getSequence())
                    .append("\n");
        }

        return result.toString();
    }

    public static MSA fromFasta(String fasta, String alphabet) {
        MSA msa = new MSA("Imported Alignment", alphabet);

        String name = null;
        StringBuilder sequence = new StringBuilder();

        for (String line : fasta.split("\\R")) {
            line = line.trim();

            if (line.isEmpty()) {
                continue;
            }

            if (line.startsWith(">")) {
                if (name != null) {
                    msa.addSequence(name, sequence.toString());
                }

                name = line.substring(1).trim();
                sequence.setLength(0);

            } else {
                if (name == null) {
                    throw new IllegalArgumentException(
                            "Invalid FASTA: missing header");
                }

                sequence.append(line);
            }
        }

        if (name != null) {
            msa.addSequence(name, sequence.toString());
        }

        return msa;
    }
}