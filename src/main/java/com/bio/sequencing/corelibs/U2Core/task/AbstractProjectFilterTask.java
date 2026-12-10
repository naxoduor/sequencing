package com.bio.sequencing.corelibs.U2Core.task;

import com.bio.sequencing.corelibs.U2Core.models.DNASequence;
import com.bio.sequencing.corelibs.U2Core.models.Document;
import com.bio.sequencing.corelibs.U2Core.models.GObject;
import com.bio.sequencing.corelibs.U2Core.models.Project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Base class for filtering objects belonging to a project.
 *
 * @param <T> type of project object being filtered
 */
public abstract class AbstractProjectFilterTask<T> {

    protected final Project project;

    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    private final List<T> filteredObjects = new ArrayList<>();

    private int processedCount;
    private int totalCount;

    protected AbstractProjectFilterTask(Project project) {
        if (project == null) {
            throw new IllegalArgumentException("Project cannot be null");
        }

        this.project = project;
    }

    /**
     * Main filtering operation.
     */
    public final void run() {
        List<T> objects = getProjectObjects();

        totalCount = objects.size();
        processedCount = 0;

        filteredObjects.clear();

        for (T object : objects) {

            if (cancelled.get()) {
                break;
            }

            if (object == null) {
                processedCount++;
                continue;
            }

            if (filterAccepts(object)) {
                filteredObjects.add(object);
            }

            processedCount++;

            onProgress(
                    processedCount,
                    totalCount
            );
        }

        onFinished();
    }

    /**
     * Defines the objects available for filtering.
     */
    protected abstract List<T> getProjectObjects();

    /**
     * Implemented by subclasses to define filtering rules.
     */
    protected abstract boolean filterAccepts(T object);

    /**
     * Called whenever filtering progress changes.
     */
    protected void onProgress(int processed, int total) {
        // Optional implementation
    }

    /**
     * Called when filtering completes or is cancelled.
     */
    protected void onFinished() {
        // Optional implementation
    }

    public void cancel() {
        cancelled.set(true);
    }

    public boolean isCancelled() {
        return cancelled.get();
    }

    public int getProgress() {
        if (totalCount == 0) {
            return 100;
        }

        return (processedCount * 100) / totalCount;
    }

    public int getProcessedCount() {
        return processedCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public List<T> getFilteredObjects() {
        return Collections.unmodifiableList(
                new ArrayList<>(filteredObjects)
        );
    }

    public static class AddObjectsToDocumentTaskExample {
        public static void main(String[] args){
            Document document = new Document(
                    "genome.fasta",
                    "/data/genome.fasta"
            );

            List<GObject> objects = List.of(
                    new DNASequence("GeneB", "ATGCCG"),
                    new DNASequence("GeneA", "ATGCGT"),
                    new DNASequence("GeneC", "ATGGTA")
            );

            AddObjectsToDocumentTask task =
                    new AddObjectsToDocumentTask(document, objects);

            task.prepare();

            if (!task.hasError()) {
                task.run();
                task.report();
            }

            System.out.println(
                    "Added objects: " + task.getAddedObjects().size()
            );
        }
    }
}