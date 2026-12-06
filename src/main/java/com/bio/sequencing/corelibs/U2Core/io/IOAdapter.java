package com.bio.sequencing.corelibs.U2Core.io;

import java.io.IOException;
import java.nio.file.Path;

public interface IOAdapter extends AutoCloseable {

    boolean open(String url) throws IOException;

    int read(byte[] buffer, int offset, int length)
            throws IOException;

    String readText(Path url) throws IOException;

    int write(
            byte[] buffer,
            int offset,
            int length) throws IOException;

    long skip(long bytes) throws IOException;

    boolean isOpen();

    boolean isEof();

    void seek(long position) throws IOException;

    long getPosition();

    long getFileSize();

    String getUrl();

    @Override
    void close() throws IOException;
}