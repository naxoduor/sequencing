package com.bio.sequencing.generic;

import java.nio.file.Path;

public interface DocumentFormat {

    boolean supports(Path file);

    DocumentModel readDocument(Path file) throws Exception;

    String getFormatName();
}