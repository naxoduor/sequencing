package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.models.DNASequence;
import com.bio.sequencing.plugins.external_tool_support.Task;

public class PairwiseAlignmentTask extends Task {

    private final DNASequence sequence1;
    private final DNASequence sequence2;
    private volatile boolean cancelled;
    private volatile int progress;


    private final PairwiseAlignmentSettings settings;

    private PairwiseAlignmentResult result;

    private Exception error;

    public PairwiseAlignmentTask(
            DNASequence sequence1,
            DNASequence sequence2,
            PairwiseAlignmentSettings settings) {

        super("Pairwise sequence alignment");

        this.sequence1 = sequence1;
        this.sequence2 = sequence2;
        this.settings = settings;
    }

    @Override
    public void execute() {

        try {

            checkCancellation();

            setProgress(0);

            // Create algorithm.
            NWAligner aligner = new NWAligner(
                    sequence1.getSequence(),
                    sequence2.getSequence(),
                    settings.getSubstitutionMatrix()
            );

            aligner.setGapPenalty(
                    settings.getGapPenalty()
            );

            checkCancellation();

            setProgress(20);

            // Perform alignment.
            MSA msa = aligner.align();

            checkCancellation();

            setProgress(90);

            // Store result.
            result = new PairwiseAlignmentResult(
                    msa,
                    aligner.getAlignmentScore()
            );

            setProgress(100);

        } catch (Exception e) {

            error = e;
            throw new RuntimeException(
                    "Pairwise alignment failed", e);
        }
    }

    public PairwiseAlignmentResult getResult() {
        return result;
    }

    public Exception getError() {
        return error;
    }

    protected void checkCancellation() {
        if (cancelled || Thread.currentThread().isInterrupted()) {
            throw new java.util.concurrent.CancellationException(
                    "Task cancelled: " );
        }
    }

    protected void setProgress(int progress) {
        this.progress = Math.max(0, Math.min(100, progress));
    }

    public int getProgress() {
        return progress;
    }

}