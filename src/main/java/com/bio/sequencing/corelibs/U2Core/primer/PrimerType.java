package com.bio.sequencing.corelibs.U2Core.primer;

public enum PrimerType {

    FORWARD,
    REVERSE,
    INTERNAL,
    UNIVERSAL,
    UNKNOWN;

    public boolean isReverse() {
        return this == REVERSE;
    }

    public boolean isForward() {
        return this == FORWARD;
    }
}