package com.bio.sequencing.corelibs.U2Core.annotation;

import java.util.*;

public class AnnotationGroup {

    private String id;
    private String name;

    private final List<Annotation> annotations =
            new ArrayList<>();

    public AnnotationGroup(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    public AnnotationGroup(String id, String name) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public void addAnnotation(Annotation annotation) {
        annotations.add(Objects.requireNonNull(annotation));
    }

    public boolean removeAnnotation(String id) {
        return annotations.removeIf(
                annotation -> annotation.getId().equals(id));
    }

    public List<Annotation> getAnnotations() {
        return Collections.unmodifiableList(annotations);
    }

    public int size() {
        return annotations.size();
    }

    public boolean isEmpty() {
        return annotations.isEmpty();
    }

    public List<Annotation> findByType(AnnotationType type) {
        return annotations.stream()
                .filter(a -> a.getType() == type)
                .toList();
    }

    public Annotation findById(String id) {
        return annotations.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}