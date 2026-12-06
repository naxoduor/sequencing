package com.bio.sequencing.corelibs.U2Core.io;

public class LocalFileAdapterFactory
        implements IOAdapterFactory {

    public static final String FACTORY_ID =
            "LOCAL_FILE_ADAPTER";

    private final LocalFileAdapter.Mode mode;

    public LocalFileAdapterFactory() {
        this(LocalFileAdapter.Mode.READ);
    }

    public LocalFileAdapterFactory(
            LocalFileAdapter.Mode mode) {
        this.mode = mode;
    }

    @Override
    public String getId() {
        return FACTORY_ID + "_" + mode;
    }

    @Override
    public String getName() {
        return "Local File Adapter";
    }

    @Override
    public boolean supports(String url) {

        if (url == null || url.isBlank()) {
            return false;
        }

        String lower = url.toLowerCase();

        return !lower.startsWith("http://")
                && !lower.startsWith("https://")
                && !lower.contains("://");
    }

    @Override
    public IOAdapter createAdapter() {
        return new LocalFileAdapter(mode);
    }
}