package com.bio.sequencing.corelibs.U2Core.io;

public class ZlibAdapterFactory
        implements IOAdapterFactory {

    public static final String FACTORY_ID =
            "ZLIB_ADAPTER";

    private final CompressionType compressionType;

    private final IOAdapterFactory sourceFactory;

    public ZlibAdapterFactory(
            IOAdapterFactory sourceFactory,
            CompressionType compressionType) {

        this.sourceFactory = sourceFactory;
        this.compressionType = compressionType;
    }

    @Override
    public String getId() {
        return FACTORY_ID + "_" + compressionType;
    }

    @Override
    public String getName() {
        return "Zlib Adapter";
    }

    @Override
    public boolean supports(String url) {

        if (url == null) {
            return false;
        }

        String lower = url.toLowerCase();

        return switch (compressionType) {
            case GZIP -> lower.endsWith(".gz");
            case ZLIB -> lower.endsWith(".zlib");
            default -> false;
        };
    }
}
