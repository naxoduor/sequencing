package com.bio.sequencing.corelibs.U2Core.task;

import com.bio.sequencing.corelibs.U2Core.models.Document;
import com.bio.sequencing.corelibs.U2Core.models.GObject;
import com.bio.sequencing.corelibs.U2Core.models.Project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Adds multiple biological objects to an existing Document.
 *
 * UGENE-inspired Java implementation.
 */
public class AddObjectsToDocumentTask extends Task {

    private final Document document;

    private final List<GObject> objectsToAdd;

    private final List<GObject> addedObjects =
            new ArrayList<>();

    public AddObjectsToDocumentTask(
            Document document,
            List<GObject> objects) {

        super("Add objects to document");

        this.document = Objects.requireNonNull(
                document, "Document cannot be null");

        this.objectsToAdd = new ArrayList<>(
                Objects.requireNonNull(
                        objects, "Objects cannot be null"));
    }

    /**
     * Validate objects before modifying the document.
     */
    @Override
    public void prepare() {

        if (objectsToAdd.isEmpty()) {
            setError("No objects provided");
            return;
        }

        for (GObject object : objectsToAdd) {

            if (object == null) {
                setError("Object collection contains null");
                return;
            }

            if (document.containsObject(object)) {
                setError(
                        "Object already exists: " + object.getName()
                );
                return;
            }
        }

        setStatus(TaskStatus.PREPARED);
    }

    /**
     * Adds objects to the document.
     */
    @Override
    public void run() {

        if (hasError()) {
            return;
        }

        setStatus(TaskStatus.RUNNING);

        try {

            document.addObjects(objectsToAdd);

            addedObjects.addAll(objectsToAdd);

        } catch (Exception e) {

            setError(
                    "Failed to add objects to document: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Finalizes the task.
     */
    @Override
    public void report() {

        if (hasError()) {
            setStatus(TaskStatus.FAILED);
            return;
        }

        setStatus(TaskStatus.FINISHED);
    }

    public Document getDocument() {
        return document;
    }

    public List<GObject> getObjectsToAdd() {
        return Collections.unmodifiableList(objectsToAdd);
    }

    public List<GObject> getAddedObjects() {
        return Collections.unmodifiableList(addedObjects);
    }

    public static class AddDocumentTaskExample {
        public static void main(String[] args){
            Project project = new Project();

            Document document = new Document(
                    "genome.fasta",
                    "/data/genome.fasta"
            );

            AddDocumentTask task = new AddDocumentTask(
                    project,
                    document
            );

            task.prepare();

            if (!task.hasError()) {
                task.run();
                task.report();
            }
        }
    }
}