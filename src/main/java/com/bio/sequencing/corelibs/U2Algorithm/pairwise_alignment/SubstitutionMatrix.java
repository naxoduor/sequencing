package com.bio.sequencing.corelibs.U2Algorithm.pairwise_alignment;

public interface SubstitutionMatrix {

    float getScore(char a, char b);

    String getAlphabet();
}