package com.bio.sequencing.corelibs.U2Core.io;

public class HttpFileAdapterFactory
        implements IOAdapterFactory {

    public static final String FACTORY_ID =
            "HTTP_FILE_ADAPTER";

    @Override
    public String getId() {
        return FACTORY_ID;
    }

    @Override
    public String getName() {
        return "HTTP File Adapter";
    }

    @Override
    public boolean supports(String url) {

        if (url == null || url.isBlank()) {
            return false;
        }

        String normalized = url.toLowerCase();

        return normalized.startsWith("http://")
                || normalized.startsWith("https://");
    }

    @Override
    public IOAdapter createAdapter() {

        return new HttpFileAdapter();
    }
}