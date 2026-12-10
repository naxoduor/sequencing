package com.bio.sequencing.corelibs.U2Core.task;


import com.bio.sequencing.corelibs.U2Core.models.Document;
import com.bio.sequencing.corelibs.U2Core.models.Project;

import java.util.Objects;

/**
 * Adds an existing Document to a Project.
 *
 * Java adaptation of UGENE AddDocumentTask.
 */
public class AddDocumentTask extends Task {

    private final Document document;
    private final Project project;

    private boolean added;

    public AddDocumentTask(Project project, Document document) {
        super("Add document to project");

        this.project = Objects.requireNonNull(
                project, "Project cannot be null"
        );

        this.document = Objects.requireNonNull(
                document, "Document cannot be null"
        );
    }

    /**
     * Validates the document before adding it.
     */
    @Override
    public void prepare() {

        if (project.containsDocument(document)) {
            setError("Document is already in the project");
            return;
        }

        if (document.getObjects() == null) {
            setError("Document has no object collection");
        }
    }

    /**
     * Performs the document registration.
     */
    @Override
    public void run() {

        if (hasError()) {
            return;
        }

        try {
            project.addDocument(document);
            added = true;

        } catch (Exception e) {
            setError(
                    "Failed to add document: " + e.getMessage()
            );
        }
    }

    /**
     * Returns the task result.
     */
    @Override
    public void report() {

        if (hasError()) {
            setStatus(TaskStatus.FAILED);
            return;
        }

        if (added) {
            setStatus(TaskStatus.FINISHED);
        }
    }

    public Document getDocument() {
        return document;
    }

    public Project getProject() {
        return project;
    }

    public boolean isAdded() {
        return added;
    }
}