package com.bio.sequencing.generic;

public class DNASequence {

    private final String name;

    private final String sequence;

    public DNASequence(String name, String sequence) {
        this.name = name;
        this.sequence = sequence;
    }

    public String getName() {
        return name;
    }

    public String getSequence() {
        return sequence;
    }

    public int length() {
        return sequence.length();
    }

    public void setName(String key) {
        
    }

    public void setSequence(String string) {
        
    }
}