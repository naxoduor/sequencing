package com.bio.sequencing.generic;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DocumentFormatRegistry {

    private final List<DocumentFormat> formats =
            new ArrayList<>();

    public DocumentFormatRegistry() {
        register(new FastaFormat());
    }

    public void register(DocumentFormat format) {
        formats.add(format);
    }

    public DocumentFormat detectFormat(Path file) {

        return formats.stream()
                .filter(format -> format.supports(file))
                .findFirst()
                .orElse(null);
    }
}