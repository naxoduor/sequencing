package com.bio.sequencing.generic;


import com.bio.sequencing.corelibs.U2Core.models.MultiSequenceAlignment;
import com.bio.sequencing.corelibs.U2Formats.ClustalWAlnFormat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DocumentModel {

    private String name;

    private Path sourcePath;

    private final List<DNASequence> sequences =
            new ArrayList<>();

    public DocumentModel(String name, Path sourcePath) {
        this.name = name;
        this.sourcePath = sourcePath;
    }

    public void addSequence(DNASequence sequence) {
        sequences.add(sequence);
    }

    public List<DNASequence> getSequences() {
        return sequences;
    }

    public String getName() {
        return name;
    }

    public Path getSourcePath() {
        return sourcePath;
    }

    public void setFormat(ClustalWAlnFormat clustalWAlnFormat) {

    }

    public void addObject(MultiSequenceAlignment msa) {

    }
}