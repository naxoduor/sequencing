package com.bio.sequencing.corelibs.U2Core.models;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;

import java.util.List;

public interface ProfileAligner {

    /**
     * Align new sequences against an existing MSA.
     *
     * Returns an expanded alignment containing
     * the original rows and new rows.
     */
    MSA alignProfile(
            MSA existingAlignment,
            List<MSARow> newSequences
    ) throws Exception;
}