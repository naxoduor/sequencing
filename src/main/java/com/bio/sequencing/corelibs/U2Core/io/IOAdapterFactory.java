package com.bio.sequencing.corelibs.U2Core.io;

public interface IOAdapterFactory {

    String getId();

    String getName();

    boolean supports(String url);

    IOAdapter createAdapter();
}