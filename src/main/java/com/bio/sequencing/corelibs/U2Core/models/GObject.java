package com.bio.sequencing.corelibs.U2Core.models;

public abstract class GObject {

    private final String name;
    private final String type;

    protected GObject(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }
}