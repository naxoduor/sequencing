package com.bio.sequencing.corelibs.U2Core.task;

import java.util.List;

public interface ProfileAligner {

    /**
     * Align new sequences against an existing MSA.
     *
     * Returns an expanded alignment containing
     * the original rows and new rows.
     */
    Msa alignProfile(
            Msa existingAlignment,
            List<MsaRow> newSequences
    ) throws Exception;
}