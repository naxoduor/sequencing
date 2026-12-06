package com.bio.sequencing.corelibs.U2Core.annotation;

import java.util.Objects;

public class U2Qualifier {

    private String name;
    private String value;

    public U2Qualifier(String name, String value) {
        this.name = Objects.requireNonNull(name);
        this.value = Objects.requireNonNull(value);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = Objects.requireNonNull(value);
    }

    public U2Qualifier copy() {
        return new U2Qualifier(name, value);
    }

    @Override
    public String toString() {
        return name + "=" + value;
    }
}