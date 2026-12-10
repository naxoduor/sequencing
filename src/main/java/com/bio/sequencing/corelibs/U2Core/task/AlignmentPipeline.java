package com.bio.sequencing.corelibs.U2Core.task;

import com.bio.sequencing.corelibs.U2Core.models.DNASequence;
import com.bio.sequencing.corelibs.U2Core.models.ProfileAligner;
import com.bio.sequencing.plugins.external_tool_support.mafft.MsaObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AlignmentPipeline {

    public static void main(String[] args) throws Exception {

        TaskScheduler scheduler = new TaskScheduler(4);

//        UgeneTask readTask = new ReadFastaTask();

        UgeneTask mafftTask = new MafftTask(
                "input.fasta",
                "mafft.fasta"
        );

//        UgeneTask clustalTask = new ClustalWTask(
//                "mafft.fasta",
//                "clustal.aln"
//        );
//
//        UgeneTask kalignTask = new KalignTask(
//                "clustal.aln",
//                "kalign.aln"
//        );

        // Define dependencies.
//        mafftTask.addSubTask(readTask);
//        clustalTask.addSubTask(mafftTask);
//        kalignTask.addSubTask(clustalTask);

        try {
//            scheduler.schedule(kalignTask).get();
        } finally {
            scheduler.shutdown();
            scheduler.awaitTermination();
        }
    }

    /**
     * Adds sequence objects to an existing multiple sequence alignment.
     *
     * UGENE-inspired Java implementation.
     */
    public static class AddSequencesToAlignmentTask extends Task {

        private final MsaObject alignmentObject;

        private final List<DNASequence> sequences;

        private final ProfileAligner aligner;

        private Msa resultAlignment;

        private int addedCount;

        public AddSequencesToAlignmentTask(
                MsaObject alignmentObject,
                List<DNASequence> sequences,
                ProfileAligner aligner) {

            super("Add sequences to alignment");

            this.alignmentObject = Objects.requireNonNull(
                    alignmentObject);

            this.sequences = new ArrayList<>(
                    Objects.requireNonNull(sequences));

            this.aligner = Objects.requireNonNull(aligner);
        }

        /**
         * Validate the alignment and incoming sequences.
         */
        @Override
        public void prepare() {

            if (sequences.isEmpty()) {
                setError("No sequences provided");
                return;
            }

            Msa current = alignmentObject.getAlignment();

            if (current == null || current.getRows().isEmpty()) {
                setError("Target alignment is empty");
                return;
            }

            for (DNASequenceObject sequence : sequences) {

                if (sequence == null) {
                    setError("Sequence cannot be null");
                    return;
                }

                if (sequence.getSequence() == null
                        || sequence.getSequence().isEmpty()) {
                    setError(
                            "Empty sequence: " + sequence.getName()
                    );
                    return;
                }

                if (!current.getAlphabet().isCompatibleWith(
                        sequence.getAlphabet())) {
                    setError(
                            "Incompatible sequence alphabet: "
                                    + sequence.getName()
                    );
                    return;
                }
            }

            setStatus(TaskStatus.PREPARED);
        }

        /**
         * Aligns incoming sequences against the existing MSA.
         */
        @Override
        public void run() {

            if (hasError()) {
                return;
            }

            setStatus(TaskStatus.RUNNING);

            try {

                // Take a snapshot so the original alignment
                // is not modified during computation.
                Msa original = alignmentObject.getAlignment();

                Msa workingAlignment = original.copy();

                List<MsaRow> newRows = new ArrayList<>();

                for (DNASequenceObject sequence : sequences) {

                    MsaRow row = new MsaRow(
                            sequence.getName(),
                            sequence.getSequence()
                    );

                    newRows.add(row);
                }

                /*
                 * The profile aligner must realign the existing
                 * profile and incoming sequences together.
                 *
                 * It returns a new MSA where every row has
                 * exactly the same aligned length.
                 */
                resultAlignment = aligner.alignProfile(
                        workingAlignment,
                        newRows
                );

                validateResult(resultAlignment);

                addedCount = newRows.size();

            } catch (Exception e) {

                setError(
                        "Failed to add sequences to alignment: "
                                + e.getMessage()
                );
            }
        }

        /**
         * Validate the resulting multiple sequence alignment.
         */
        private void validateResult(Msa msa) {

            if (msa == null || msa.getRows().isEmpty()) {
                throw new IllegalStateException(
                        "Aligner returned an empty alignment"
                );
            }

            int expectedLength =
                    msa.getRows().get(0).getAlignedSequence().length();

            for (MsaRow row : msa.getRows()) {

                if (row.getAlignedSequence().length()
                        != expectedLength) {

                    throw new IllegalStateException(
                            "Invalid MSA: rows have different lengths"
                    );
                }
            }

            int expectedRows =
                    alignmentObject.getAlignment().getRows().size()
                            + sequences.size();

            if (msa.getRows().size() != expectedRows) {
                throw new IllegalStateException(
                        "Unexpected number of alignment rows"
                );
            }
        }

        /**
         * Commit the new alignment after successful computation.
         */
        @Override
        public void report() {

            if (hasError()) {
                setStatus(TaskStatus.FAILED);
                return;
            }

            try {

                alignmentObject.replaceAlignment(resultAlignment);

                setStatus(TaskStatus.FINISHED);

            } catch (Exception e) {

                setError(
                        "Could not update alignment object: "
                                + e.getMessage()
                );

                setStatus(TaskStatus.FAILED);
            }
        }

        public Msa getResultAlignment() {
            return resultAlignment;
        }

        public int getAddedCount() {
            return addedCount;
        }

        public MsaObject getAlignmentObject() {
            return alignmentObject;
        }
    }
}