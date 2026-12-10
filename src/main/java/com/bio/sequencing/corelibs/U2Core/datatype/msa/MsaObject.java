package com.bio.sequencing.corelibs.U2Core.datatype.msa;


import com.bio.sequencing.corelibs.U2Core.models.GObject;

import java.util.Objects;

public class MsaObject extends GObject {

    private MSA alignment;

    private long version;

    public MsaObject(String name, MSA alignment) {
        super(name, "MULTIPLE_ALIGNMENT");
        this.alignment = Objects.requireNonNull(alignment);
    }

    public synchronized MSA getAlignment() {
        return alignment.copy();
    }

    public synchronized void replaceAlignment(Msa newAlignment) {
        alignment.replaceWith(
                Objects.requireNonNull(newAlignment)
        );

        version++;
    }

    public synchronized long getVersion() {
        return version;
    }
}