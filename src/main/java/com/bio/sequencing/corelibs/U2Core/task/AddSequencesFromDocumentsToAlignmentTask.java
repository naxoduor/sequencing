package com.bio.sequencing.corelibs.U2Core.task;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MsaObject;
import com.bio.sequencing.corelibs.U2Core.models.DNASequence;
import com.bio.sequencing.corelibs.U2Core.models.Document;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Adds sequences from loaded Documents to an existing
 * MultipleSequenceAlignmentObject.
 *
 * Source documents must contain sequences that are already
 * aligned to the target alignment's coordinate system.
 */
public class AddSequencesFromDocumentsToAlignmentTask extends Task {

    private final List<Document> sourceDocuments;

    private final MsaObject targetAlignmentObject;

    private final List<MSARow
            > rowsToAdd = new ArrayList<>();

    private int processedDocuments;

    private int processedSequences;

    private int addedSequences;

    public AddSequencesFromDocumentsToAlignmentTask(
            List<Document> sourceDocuments,
            MsaObject targetAlignmentObject) {

        super("Add sequences from documents to alignment");

        if (sourceDocuments == null || sourceDocuments.isEmpty()) {
            throw new IllegalArgumentException(
                    "Source documents cannot be empty");
        }

        if (targetAlignmentObject == null) {
            throw new IllegalArgumentException(
                    "Target alignment cannot be null");
        }

        this.sourceDocuments = new ArrayList<>(sourceDocuments);
        this.targetAlignmentObject = targetAlignmentObject;
    }

    @Override
    protected void runTask() throws Exception {

        checkCancellation();

        validateTargetAlignment();

        // Phase 1: Extract sequences from source documents.
        extractSequences();

        checkCancellation();

        // Phase 2: Validate extracted alignment rows.
        validateRows();

        checkCancellation();

        // Phase 3: Add rows to the target alignment.
        addRowsToAlignment();

        setProgress(100);
    }

    /**
     * Ensures the target alignment exists.
     */
    private void validateTargetAlignment() {

        MSA alignment =
                targetAlignmentObject.getAlignment();

        if (alignment == null) {
            throw new IllegalStateException(
                    "Target alignment is not initialized");
        }
    }

    /**
     * Extract sequences from all source documents.
     */
    private void extractSequences() throws Exception {

        int totalDocuments = sourceDocuments.size();

        for (Document document : sourceDocuments) {

            checkCancellation();

            if (document == null) {
                continue;
            }

            List<SequenceObject> sequenceObjects =
                    document.getSequenceObjects();

            if (sequenceObjects == null) {
                processedDocuments++;
                continue;
            }

            for (SequenceObject sequenceObject : sequenceObjects) {

                checkCancellation();

                if (sequenceObject == null) {
                    continue;
                }

                DNASequence sequence = sequenceObject.getSequence();

                if (sequence == null) {
                    continue;
                }

                String name = sequenceObject.getName();

                String sequenceData = sequence.getSequence();

                if (sequenceData == null || sequenceData.isBlank()) {
                    continue;
                }

                MSARow row = new MSARow(
                        name,
                        sequenceData
                );

                rowsToAdd.add(row);

                processedSequences++;
            }

            processedDocuments++;

            setProgress(
                    (processedDocuments * 60) / totalDocuments
            );
        }
    }

    /**
     * Validate incoming sequences against the target alignment.
     *
     * This implementation requires sequences to already have
     * the same alignment length as the target.
     */
    private void validateRows() {

        MSA alignment =
                targetAlignmentObject.getAlignment();

        int alignmentLength = alignment.getAlignmentLength();

        if (rowsToAdd.isEmpty()) {
            throw new IllegalStateException(
                    "No valid sequences found in source documents");
        }

        for (AlignmentRow row : rowsToAdd) {

            String sequence = row.getSequence();

            if (sequence.length() != alignmentLength) {
                throw new IllegalArgumentException(
                        "Sequence " + row.getName()
                                + " has length " + sequence.length()
                                + ", expected " + alignmentLength
                );
            }
        }

        setProgress(80);
    }

    /**
     * Append the extracted rows to the existing MSA.
     */
    private void addRowsToAlignment() {

        MultipleSequenceAlignment alignment =
                targetAlignmentObject.getAlignment();

        synchronized (alignment) {

            for (AlignmentRow row : rowsToAdd) {

                checkCancellation();

                alignment.addRow(row);

                addedSequences++;
            }
        }
    }

    public int getProcessedDocuments() {
        return processedDocuments;
    }

    public int getProcessedSequences() {
        return processedSequences;
    }

    public int getAddedSequences() {
        return addedSequences;
    }

    public MultipleSequenceAlignmentObject getTargetAlignmentObject() {
        return targetAlignmentObject;
    }

    public List<AlignmentRow> getRowsToAdd() {
        return List.copyOf(rowsToAdd);
    }
}