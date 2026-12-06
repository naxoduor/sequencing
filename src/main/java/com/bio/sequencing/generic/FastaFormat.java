package com.bio.sequencing.generic;


import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FastaFormat implements DocumentFormat {

    @Override
    public boolean supports(Path file) {
        String name = file.toString().toLowerCase();

        return name.endsWith(".fasta")
                || name.endsWith(".fa")
                || name.endsWith(".fna");
    }

    @Override
    public DocumentModel readDocument(Path file)
            throws Exception {

        DocumentModel document =
                new DocumentModel(
                        file.getFileName().toString(),
                        file);

        List<String> lines = Files.readAllLines(file);

        String sequenceName = null;
        StringBuilder sequence = new StringBuilder();

        for (String line : lines) {

            line = line.trim();

            if (line.isEmpty()) {
                continue;
            }

            if (line.startsWith(">")) {

                if (sequenceName != null) {
                    document.addSequence(
                            new DNASequence(
                                    sequenceName,
                                    sequence.toString()));
                }

                sequenceName = line.substring(1);
                sequence.setLength(0);

            } else {
                if (sequenceName == null) {
                    throw new IllegalArgumentException(
                            "Invalid FASTA: sequence header missing");
                }

                sequence.append(line);
            }
        }

        if (sequenceName != null) {
            document.addSequence(
                    new DNASequence(
                            sequenceName,
                            sequence.toString()));
        }

        return document;
    }

    @Override
    public String getFormatName() {
        return "FASTA";
    }
}