package com.bio.sequencing.corelibs.U2Core.annotation;

import com.bio.sequencing.corelibs.U2Core.models.U2Region;

import java.util.*;

public class AnnotationTable {

    private String id;
    private String name;

    private final List<AnnotationGroup> groups =
            new ArrayList<>();

    public AnnotationTable(String name) {
        this.id = UUID.randomUUID().toString();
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

    public void addGroup(AnnotationGroup group) {
        groups.add(Objects.requireNonNull(group));
    }

    public List<AnnotationGroup> getGroups() {
        return Collections.unmodifiableList(groups);
    }

    public AnnotationGroup findGroup(String name) {
        return groups.stream()
                .filter(g -> g.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public List<Annotation> getAllAnnotations() {
        return groups.stream()
                .flatMap(g -> g.getAnnotations().stream())
                .toList();
    }

    public List<Annotation> findOverlapping(
            U2Region region) {

        return getAllAnnotations().stream()
                .filter(a -> a.overlaps(region))
                .toList();
    }

    public List<Annotation> findByType(
            AnnotationType type) {

        return getAllAnnotations().stream()
                .filter(a -> a.getType() == type)
                .toList();
    }

    public boolean removeAnnotation(String annotationId) {
        return groups.stream()
                .anyMatch(g ->
                        g.removeAnnotation(annotationId));
    }
}