package com.bio.sequencing.corelibs.U2Formats;

import com.bio.sequencing.corelibs.U2Core.io.IOAdapter;
import com.bio.sequencing.corelibs.U2Core.models.MultiSequenceAlignment;
import com.bio.sequencing.generic.DNASequence;
import com.bio.sequencing.generic.DocumentModel;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * UGENE-inspired ClustalW alignment format.
 * <p>
 * Supports:
 * - Reading CLUSTAL alignment files
 * - Multiple alignment blocks
 * - Sequence identifiers
 * - Residue counts
 * - Consensus lines
 * - Writing CLUSTAL alignment files
 */
public class ClustalWAlnFormat {

    public IOAdapter reader;

    public ClustalWAlnFormat(IOAdapter reader) {
        this.reader = reader;
    }

    private static final String DEFAULT_HEADER = "CLUSTAL W multiple sequence alignment";

    private static final int DEFAULT_BLOCK_SIZE = 60;

    public static class AlignedSequence {
        private final String name;
        private final String sequence;

        public AlignedSequence(String name, String sequence) {
            this.name = Objects.requireNonNull(name);
            this.sequence = Objects.requireNonNull(sequence);
        }

        public String getName() {
            return name;
        }

        public String getSequence() {
            return sequence;
        }
    }

    public static class Alignment {
        private final List<AlignedSequence> sequences;
        private final String header;

        public Alignment(String header, List<AlignedSequence> sequences) {

            this.header = header;
            this.sequences = new ArrayList<>(sequences);
            validate();
        }

        private void validate() {
            if (sequences.isEmpty()) {
                throw new IllegalArgumentException("Alignment contains no sequences");
            }

            int length = sequences.get(0).getSequence().length();

            Set<String> names = new HashSet<>();

            for (AlignedSequence sequence : sequences) {

                if (!names.add(sequence.getName())) {
                    throw new IllegalArgumentException("Duplicate sequence name: " + sequence.getName());
                }

                if (sequence.getSequence().length() != length) {
                    throw new IllegalArgumentException("Sequences have different alignment lengths");
                }
            }
        }

        public List<AlignedSequence> getSequences() {
            return Collections.unmodifiableList(sequences);
        }

        public String getHeader() {
            return header;
        }

        public int getAlignmentLength() {
            return sequences.get(0).getSequence().length();
        }

        public int getSequenceCount() {
            return sequences.size();
        }
    }

    /**
     * Check whether a file is a CLUSTAL alignment.
     */
    public boolean isSupported(Path file) throws IOException {

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {

            String firstLine = reader.readLine();

            return firstLine != null && firstLine.trim().toUpperCase(Locale.ROOT).startsWith("CLUSTAL");
        }
    }

    /**
     * Read CLUSTAL alignment.
     */
    public Alignment read(Path file) throws IOException {

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {

            return read(reader);
        }
    }

    public Alignment read(Reader input) throws IOException {

        BufferedReader reader = input instanceof BufferedReader ? (BufferedReader) input : new BufferedReader(input);

        String header = reader.readLine();

        if (header == null || !header.trim().toUpperCase(Locale.ROOT).startsWith("CLUSTAL")) {

            throw new IOException("Invalid CLUSTAL file header");
        }

        LinkedHashMap<String, StringBuilder> sequences = new LinkedHashMap<>();

        LinkedHashMap<String, Integer> blockLengths = new LinkedHashMap<>();

        String line;

        while ((line = reader.readLine()) != null) {

            String trimmed = line.trim();

            if (trimmed.isEmpty()) {
                continue;
            }

            // Consensus line: *, : and .
            if (trimmed.matches("[*:.\\s]+")) {
                continue;
            }

            String[] parts = trimmed.split("\\s+");

            if (parts.length < 2) {
                continue;
            }

            String name = parts[0];
            String residues = parts[1];

            // Ignore malformed sequence rows.
            if (!residues.matches("[A-Za-z*?.-]+")) {
                throw new IOException("Invalid alignment residues: " + residues);
            }

            sequences.computeIfAbsent(name, key -> new StringBuilder());

            sequences.get(name).append(residues);

            blockLengths.merge(name, residues.length(), Integer::sum);
        }

        if (sequences.isEmpty()) {
            throw new IOException("No sequences found");
        }

        int expectedLength = -1;

        List<AlignedSequence> result = new ArrayList<>();

        for (Map.Entry<String, StringBuilder> entry : sequences.entrySet()) {

            int length = entry.getValue().length();

            if (expectedLength == -1) {
                expectedLength = length;
            } else if (expectedLength != length) {
                throw new IOException("Inconsistent alignment length for sequence " + entry.getKey());
            }

            result.add(new AlignedSequence(entry.getKey(), entry.getValue().toString()));
        }

        return new Alignment(header, result);
    }

    /**
     * Write alignment to CLUSTAL format.
     */
    public void write(Alignment alignment, Path file) throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {

            write(alignment, writer);
        }
    }

    public void write(Alignment alignment, Writer output) throws IOException {

        BufferedWriter writer = output instanceof BufferedWriter ? (BufferedWriter) output : new BufferedWriter(output);

        String header = alignment.getHeader() == null ? DEFAULT_HEADER : alignment.getHeader();

        writer.write(header);
        writer.newLine();
        writer.newLine();

        int maxNameLength = alignment.getSequences().stream().mapToInt(s -> s.getName().length()).max().orElse(10);

        int blockSize = DEFAULT_BLOCK_SIZE;

        int alignmentLength = alignment.getAlignmentLength();

        for (int offset = 0; offset < alignmentLength; offset += blockSize) {

            int end = Math.min(offset + blockSize, alignmentLength);

            for (AlignedSequence sequence : alignment.getSequences()) {

                String residues = sequence.getSequence().substring(offset, end);

                writer.write(String.format(Locale.ROOT, "%-" + (maxNameLength + 4) + "s%s", sequence.getName(), residues));

                writer.write(" " + countResidues(sequence.getSequence(), end));

                writer.newLine();
            }

            // Consensus line
            String consensus = calculateConsensus(alignment, offset, end);

            writer.write(" ".repeat(maxNameLength + 4));
            writer.write(consensus);
            writer.newLine();
            writer.newLine();
        }

        writer.flush();
    }

    private int countResidues(String sequence, int end) {

        int count = 0;

        for (int i = 0; i < end; i++) {

            char c = sequence.charAt(i);

            if (c != '-' && c != '.') {
                count++;
            }
        }

        return count;
    }

    /**
     * Generates '*' for columns containing identical
     * non-gap residues. Other conservation symbols
     * require a substitution matrix.
     */
    private String calculateConsensus(Alignment alignment, int start, int end) {

        StringBuilder consensus = new StringBuilder();

        for (int position = start; position < end; position++) {

            char first = alignment.getSequences().get(0).getSequence().charAt(position);

            boolean identical = first != '-' && first != '.';

            for (AlignedSequence sequence : alignment.getSequences()) {

                char current = sequence.getSequence().charAt(position);

                if (Character.toUpperCase(current) != Character.toUpperCase(first)) {

                    identical = false;
                    break;
                }
            }

            consensus.append(identical ? '*' : ' ');
        }

        return consensus.toString();
    }

    @Override
    public DocumentModel loadTextDocument(Path url) throws IOException {

        String sequences = reader.readText(url);

        List<DNASequence> parsed = parseSequences(sequences);

        MultiSequenceAlignment msa = new MultiSequenceAlignment();

//        msa.setName(textDocument.getName());

        for (DNASequence sequence : parsed) {

            msa.addSequence(sequence);
        }

        DocumentModel document = new DocumentModel("name", url);

//        document.setName(textDocument.getName());
        document.setFormat(this);
        document.addObject(msa);

        return document;
    }

    private List<DNASequence> parseSequences(String text) throws IOException {

        LinkedHashMap<String, StringBuilder> sequences = new LinkedHashMap<>();

        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {

            String header = reader.readLine();

            if (header == null || !header.trim().toUpperCase(Locale.ROOT).startsWith("CLUSTAL")) {

                throw new IOException("Invalid CLUSTAL alignment");
            }

            String line;

            while ((line = reader.readLine()) != null) {

                String trimmed = line.trim();

                if (trimmed.isEmpty()) {
                    continue;
                }

                // Skip consensus lines
                if (trimmed.matches("[*:.\\s]+")) {
                    continue;
                }

                String[] parts = trimmed.split("\\s+");

                if (parts.length < 2) {
                    continue;
                }

                String name = parts[0];
                String residues = parts[1];

                if (!residues.matches("[A-Za-z*?.-]+")) {
                    continue;
                }

                sequences.computeIfAbsent(name, key -> new StringBuilder()).append(residues);
            }
        }

        List<DNASequence> result = new ArrayList<>();

        for (Map.Entry<String, StringBuilder> entry : sequences.entrySet()) {

            DNASequence sequence = new DNASequence(entry.getKey(), entry.getValue().toString());


            result.add(sequence);
        }

        return result;
    }
}


