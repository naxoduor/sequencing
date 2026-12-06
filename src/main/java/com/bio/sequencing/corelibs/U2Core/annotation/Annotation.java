package com.bio.sequencing.corelibs.U2Core.annotation;

import java.util.*;
import com.bio.sequencing.corelibs.U2Core.models.U2Region;


public class Annotation {

    private String id;
    private String name;
    private AnnotationType type;

    private U2Location location;

    private final List<U2Qualifier> qualifiers =
            new ArrayList<>();

    private boolean visible = true;
    private boolean selected;
    private String description;

    public Annotation(String name) {
        this(UUID.randomUUID().toString(),
                name,
                AnnotationType.UNKNOWN,
                new U2Location());
    }

    public Annotation(
            String id,
            String name,
            AnnotationType type,
            U2Location location) {

        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
        this.location = Objects.requireNonNull(location);
    }

    // Identity

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public AnnotationType getType() {
        return type;
    }

    public void setType(AnnotationType type) {
        this.type = Objects.requireNonNull(type);
    }

    // Location

    public U2Location getLocation() {
        return location;
    }

    public void setLocation(U2Location location) {
        this.location = Objects.requireNonNull(location);
    }

    public void addRegion(U2Region region) {
        location.addRegion(region);
    }

    public List<U2Region> getRegions() {
        return location.getRegions();
    }

    public U2Strand getStrand() {
        return location.getStrand();
    }

    public void setStrand(U2Strand strand) {
        location.setStrand(strand);
    }

    public long getStart() {
        return location.getStart();
    }

    public long getEnd() {
        return location.getEnd();
    }

    public long getLength() {
        return location.getTotalLength();
    }

    // Qualifiers

    public void addQualifier(U2Qualifier qualifier) {
        qualifiers.add(Objects.requireNonNull(qualifier));
    }

    public void addQualifier(String name, String value) {
        addQualifier(new U2Qualifier(name, value));
    }

    public List<U2Qualifier> getQualifiers() {
        return Collections.unmodifiableList(qualifiers);
    }

    public List<String> getQualifierValues(String name) {
        return qualifiers.stream()
                .filter(q -> q.getName().equals(name))
                .map(U2Qualifier::getValue)
                .toList();
    }

    public String getQualifierValue(String name) {
        return qualifiers.stream()
                .filter(q -> q.getName().equals(name))
                .map(U2Qualifier::getValue)
                .findFirst()
                .orElse(null);
    }

    public void removeQualifiers(String name) {
        qualifiers.removeIf(q -> q.getName().equals(name));
    }

    public void clearQualifiers() {
        qualifiers.clear();
    }

    // Display properties

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Operations

    public boolean overlaps(U2Region region) {
        return location.getRegions().stream()
                .anyMatch(r -> r.intersects(region));
    }

    public Annotation copy() {
        Annotation copy = new Annotation(
                UUID.randomUUID().toString(),
                name,
                type,
                location.copy());

        copy.visible = visible;
        copy.selected = selected;
        copy.description = description;

        qualifiers.forEach(q ->
                copy.addQualifier(q.copy()));

        return copy;
    }

    @Override
    public String toString() {
        return "Annotation{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", start=" + getStart() +
                ", end=" + getEnd() +
                ", strand=" + getStrand() +
                '}';
    }
}