package com.bio.sequencing.corelibs.U2Core.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.InflaterInputStream;
import java.util.zip.DeflaterOutputStream;

public class ZlibAdapter implements IOAdapter {

    private final IOAdapter sourceAdapter;

    private final CompressionType compressionType;

    private InputStream inputStream;

    private OutputStream outputStream;

    private String url;

    private boolean open;

    private boolean eof;

    private long bytesRead;

    public ZlibAdapter(
            IOAdapter sourceAdapter,
            CompressionType compressionType) {

        this.sourceAdapter = sourceAdapter;
        this.compressionType = compressionType;
    }

    @Override
    public boolean open(String url) throws IOException {

        close();

        this.url = url;

        sourceAdapter.open(url);

        if (compressionType == CompressionType.NONE) {

            open = true;

            return true;
        }

        if (compressionType == CompressionType.GZIP) {

            inputStream = new GZIPInputStream(
                    new AdapterInputStream(sourceAdapter));

        } else if (compressionType == CompressionType.ZLIB) {

            inputStream = new InflaterInputStream(
                    new AdapterInputStream(sourceAdapter));
        }

        open = true;

        eof = false;

        bytesRead = 0;

        return true;
    }

    @Override
    public int read(
            byte[] buffer,
            int offset,
            int length) throws IOException {

        ensureOpen();

        if (compressionType == CompressionType.NONE) {

            int count = sourceAdapter.read(
                    buffer, offset, length);

            if (count == -1) {
                eof = true;
            }

            return count;
        }

        int count = inputStream.read(
                buffer, offset, length);

        if (count == -1) {
            eof = true;
        } else {
            bytesRead += count;
        }

        return count;
    }

    @Override
    public int write(
            byte[] buffer,
            int offset,
            int length) throws IOException {

        ensureOpen();

        if (outputStream == null) {
            throw new IOException(
                    "Adapter is not opened for writing");
        }

        outputStream.write(buffer, offset, length);

        return length;
    }

    @Override
    public long skip(long bytes) throws IOException {

        ensureOpen();

        if (inputStream == null) {
            throw new IOException(
                    "Skipping is not supported");
        }

        long skipped = inputStream.skip(bytes);

        bytesRead += skipped;

        return skipped;
    }

    @Override
    public void seek(long position) throws IOException {

        throw new UnsupportedOperationException(
                "Seeking compressed streams is not supported");
    }

    @Override
    public long getPosition() {

        return bytesRead;
    }

    @Override
    public long getFileSize() {

        return sourceAdapter.getFileSize();
    }

    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    public boolean isEof() {
        return eof;
    }

    @Override
    public String getUrl() {
        return url;
    }

    private void ensureOpen() throws IOException {

        if (!open) {
            throw new IOException(
                    "ZlibAdapter is not open");
        }
    }

    @Override
    public void close() throws IOException {

        IOException exception = null;

        try {

            if (outputStream != null) {
                outputStream.close();
            } else if (inputStream != null) {
                inputStream.close();
            }

        } catch (IOException e) {
            exception = e;
        }

        inputStream = null;
        outputStream = null;

        try {
            sourceAdapter.close();
        } catch (IOException e) {
            if (exception == null) {
                exception = e;
            } else {
                exception.addSuppressed(e);
            }
        }

        open = false;
        eof = false;
        bytesRead = 0;
        url = null;

        if (exception != null) {
            throw exception;
        }
    }

    private static class AdapterInputStream
            extends InputStream {

        private final IOAdapter adapter;

        private final byte[] singleByte = new byte[1];

        AdapterInputStream(IOAdapter adapter) {
            this.adapter = adapter;
        }

        @Override
        public int read() throws IOException {

            int count = adapter.read(
                    singleByte, 0, 1);

            if (count == -1) {
                return -1;
            }

            return singleByte[0] & 0xff;
        }

        @Override
        public int read(
                byte[] buffer,
                int offset,
                int length) throws IOException {

            return adapter.read(
                    buffer, offset, length);
        }

        @Override
        public void close() {
            // Parent ZlibAdapter owns the source adapter.
        }
    }
}