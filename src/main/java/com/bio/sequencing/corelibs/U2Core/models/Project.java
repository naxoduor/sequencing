package com.bio.sequencing.corelibs.U2Core.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Project {

    private final List<Document> documents =
            new ArrayList<>();

    private final ReadWriteLock lock =
            new ReentrantReadWriteLock();

    public void addDocument(Document document) {

        lock.writeLock().lock();

        try {
            if (containsDocumentInternal(document)) {
                throw new IllegalStateException(
                        "Document already exists in project"
                );
            }

            documents.add(document);

            document.setProject(this);

        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean removeDocument(Document document) {

        lock.writeLock().lock();

        try {
            boolean removed = documents.remove(document);

            if (removed) {
                document.setProject(null);
            }

            return removed;

        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean containsDocument(Document document) {

        lock.readLock().lock();

        try {
            return containsDocumentInternal(document);

        } finally {
            lock.readLock().unlock();
        }
    }

    private boolean containsDocumentInternal(Document document) {
        return documents.contains(document);
    }

    public List<Document> getDocuments() {

        lock.readLock().lock();

        try {
            return Collections.unmodifiableList(
                    new ArrayList<>(documents)
            );

        } finally {
            lock.readLock().unlock();
        }
    }
}