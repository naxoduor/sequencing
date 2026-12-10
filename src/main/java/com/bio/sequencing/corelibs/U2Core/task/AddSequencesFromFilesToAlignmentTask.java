package com.bio.sequencing.corelibs.U2Core.task;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MsaObject;
import com.bio.sequencing.corelibs.U2Core.models.DNASequence;
import com.bio.sequencing.corelibs.U2Core.models.Document;
import com.bio.sequencing.corelibs.U2Core.models.DocumentLoader;
import com.bio.sequencing.corelibs.U2Core.models.GObject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Loads sequences from files and adds them to an
 * existing multiple sequence alignment.
 */
public class AddSequencesFromFilesToAlignmentTask
        extends Task {

    private final MsaObject alignmentObject;

    private final List<Path> files;

    private final DocumentLoader documentLoader;

    private final ProfileAligner profileAligner;

    private final List<DNASequence> loadedSequences =
            new ArrayList<>();

    private MSA resultAlignment;

    private long originalVersion;

    public AddSequencesFromFilesToAlignmentTask(
            MsaObject alignmentObject,
            List<Path> files,
            DocumentLoader documentLoader,
            ProfileAligner profileAligner) {

        super("Add sequences from files to alignment");

        this.alignmentObject = Objects.requireNonNull(
                alignmentObject);

        this.files = new ArrayList<>(
                Objects.requireNonNull(files));

        this.documentLoader = Objects.requireNonNull(
                documentLoader);

        this.profileAligner = Objects.requireNonNull(
                profileAligner);
    }

    /**
     * Validate input files and target alignment.
     */
    @Override
    public void prepare() {

        if (files.isEmpty()) {
            setError("No input files provided");
            return;
        }

        MSA existingAlignment =
                alignmentObject.getAlignment();

        if (existingAlignment == null
                || existingAlignment.getRows().isEmpty()) {

            setError("Target alignment is empty");
            return;
        }

        for (Path file : files) {

            if (file == null
                    || !Files.exists(file)
                    || !Files.isRegularFile(file)
                    || !Files.isReadable(file)) {

                setError("Invalid or unreadable file: " + file);
                return;
            }
        }

        originalVersion = alignmentObject.getVersion();

        setStatus(TaskStatus.PREPARED);
    }

    /**
     * Load documents, extract sequences and align them.
     */
    @Override
    public void run() {

        if (hasError()) {
            return;
        }

        setStatus(TaskStatus.RUNNING);

        try {

            // Step 1: Load sequences from every input file.
            loadSequencesFromFiles();

            if (loadedSequences.isEmpty()) {
                throw new IllegalStateException(
                        "No sequence objects found in input files");
            }

            // Step 2: Convert sequence objects into MSA rows.
            List<MSARow> newRows = createAlignmentRows();

            // Step 3: Get a snapshot of the existing alignment.
            MSA existingAlignment =
                    alignmentObject.getAlignment();

            // Step 4: Align new sequences against existing MSA.
            resultAlignment = profileAligner.alignProfile(
                    existingAlignment,
                    newRows
            );

            // Step 5: Validate the result.
            validateAlignment(resultAlignment);

        } catch (Exception e) {

            setError(
                    "Failed to add sequences from files: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Load each file using the existing DocumentModel.
     */
    private void loadSequencesFromFiles() throws Exception {

        for (Path file : files) {

            if (isCancelled()) {
                return;
            }

            Document document = documentLoader.load(file);

            if (document == null) {
                throw new IllegalStateException(
                        "Could not load document: " + file);
            }

            extractSequenceObjects(document);
        }
    }

    /**
     * Extract sequence objects from a loaded document.
     */
    private void extractSequenceObjects(Document document) {

        for (GObject object : document.getObjects()) {

            if (object instanceof DNASequenceObject sequence) {

                loadedSequences.add(sequence);
            }
        }
    }

    /**
     * Convert DNASequenceObjects to MsaRows.
     */
    private List<MsaRow> createAlignmentRows() {

        List<MsaRow> rows = new ArrayList<>();

        for (DNASequenceObject sequence : loadedSequences) {

            if (sequence.getSequence() == null
                    || sequence.getSequence().isBlank()) {

                throw new IllegalArgumentException(
                        "Empty sequence: " + sequence.getName());
            }

            rows.add(new MsaRow(
                    sequence.getName(),
                    sequence.getSequence()
            ));
        }

        return rows;
    }

    /**
     * Validate the resulting alignment.
     */
    private void validateAlignment(Msa msa) {

        if (msa == null || msa.getRows().isEmpty()) {
            throw new IllegalStateException(
                    "Alignment algorithm returned no results");
        }

        int expectedRows =
                alignmentObject.getAlignment().getRowCount()
                        + loadedSequences.size();

        if (msa.getRowCount() != expectedRows) {
            throw new IllegalStateException(
                    "Unexpected number of alignment rows");
        }

        int alignmentLength = msa.getLength();

        for (MsaRow row : msa.getRows()) {

            if (row.getAlignedSequence().length()
                    != alignmentLength) {

                throw new IllegalStateException(
                        "Invalid alignment row length");
            }
        }
    }

    /**
     * Commit the updated alignment.
     */
    @Override
    public void report() {

        if (hasError()) {
            setStatus(TaskStatus.FAILED);
            return;
        }

        if (isCancelled()) {
            setStatus(TaskStatus.CANCELLED);
            return;
        }

        try {

            alignmentObject.replaceAlignmentIfVersion(
                    originalVersion,
                    resultAlignment
            );

            setStatus(TaskStatus.FINISHED);

        } catch (Exception e) {

            setError(
                    "Could not commit updated alignment: "
                            + e.getMessage()
            );

            setStatus(TaskStatus.FAILED);
        }
    }

    public List<DNASequenceObject> getLoadedSequences() {
        return List.copyOf(loadedSequences);
    }

    public Msa getResultAlignment() {
        return resultAlignment;
    }

    public int getLoadedSequenceCount() {
        return loadedSequences.size();
    }
}