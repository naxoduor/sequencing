package com.bio.sequencing.corelibs.U2Core.annotation;

public enum U2Strand {

    DIRECT,
    COMPLEMENTARY,
    BOTH,
    UNKNOWN;

    public boolean isReverse() {
        return this == COMPLEMENTARY;
    }

    public boolean isForward() {
        return this == DIRECT;
    }

    public U2Strand opposite() {
        return switch (this) {
            case DIRECT -> COMPLEMENTARY;
            case COMPLEMENTARY -> DIRECT;
            default -> this;
        };
    }
}