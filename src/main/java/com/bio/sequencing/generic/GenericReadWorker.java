package com.bio.sequencing.generic;


import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class GenericReadWorker {

    private final Path inputFile;

    private DocumentModel document;

    private CompletableFuture<DocumentModel> readTask;

    private final DocumentFormatRegistry formatRegistry;

    public GenericReadWorker(
            Path inputFile,
            DocumentFormatRegistry formatRegistry) {

        this.inputFile = inputFile;
        this.formatRegistry = formatRegistry;
    }

    /**
     * Initialize and start the reading operation.
     */
    public void prepare() {

        System.out.println(
                "Reading input file: " + inputFile);

        DocumentFormat format =
                formatRegistry.detectFormat(inputFile);

        if (format == null) {
            throw new IllegalArgumentException(
                    "Unsupported document format: " + inputFile);
        }

        readTask = CompletableFuture.supplyAsync(() -> {

            try {
                return format.readDocument(inputFile);

            } catch (Exception e) {
                throw new RuntimeException(
                        "Failed to read document", e);
            }
        });
    }

    /**
     * Called when the asynchronous read operation finishes.
     */
    public void onSubTaskFinished() {

        if (readTask == null || !readTask.isDone()) {
            return;
        }

        document = readTask.join();

        System.out.println(
                "Document loaded: " + document.getName());

        System.out.println(
                "Sequences loaded: " +
                        document.getSequences().size());

        onDocumentLoaded(document);
    }

    /**
     * Makes the loaded document available to downstream workers.
     */
    protected void onDocumentLoaded(DocumentModel document) {

        List<DNASequence> sequences =
                document.getSequences();

        if (sequences.isEmpty()) {
            throw new IllegalStateException(
                    "No sequences found in input document");
        }

        System.out.println(
                "GenericReadWorker completed successfully");
    }

    public DocumentModel getDocument() {
        return document;
    }

    public boolean isFinished() {
        return readTask != null && readTask.isDone();
    }
}