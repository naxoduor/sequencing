package com.bio.sequencing.corelibs.U2Core.io;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LocalFileAdapter implements IOAdapter {

    public enum Mode {
        READ,
        WRITE,
        READ_WRITE,
        APPEND
    }

    private RandomAccessFile file;

    private String url;

    private Mode mode = Mode.READ;

    private boolean eof = false;

    private boolean open = false;

    private long fileSize = 0;

    public LocalFileAdapter() {
    }

    public LocalFileAdapter(Mode mode) {
        this.mode = mode;
    }

    @Override
    public boolean open(String url) throws IOException {

        close();

        Path path = resolvePath(url);

        File localFile = path.toFile();

        if (mode == Mode.READ && !localFile.exists()) {
            throw new IOException(
                    "File does not exist: " + path);
        }

        if (mode == Mode.WRITE || mode == Mode.APPEND) {

            File parent = localFile.getParentFile();

            if (parent != null && !parent.exists()) {
                if (!parent.mkdirs()) {
                    throw new IOException(
                            "Cannot create directory: " + parent);
                }
            }
        }

        String accessMode =
                mode == Mode.READ ? "r" : "rw";

        file = new RandomAccessFile(
                localFile, accessMode);

        if (mode == Mode.WRITE) {
            file.setLength(0);
        }

        if (mode == Mode.APPEND) {
            file.seek(file.length());
        }

        this.url = path.toAbsolutePath().toString();

        this.fileSize = file.length();

        this.eof = false;

        this.open = true;

        return true;
    }

    private Path resolvePath(String url) throws IOException {

        try {

            URI uri = URI.create(url);

            if ("file".equalsIgnoreCase(uri.getScheme())) {
                return Paths.get(uri);
            }

            if (uri.getScheme() != null) {
                throw new IOException(
                        "Unsupported protocol: " + uri.getScheme());
            }

            return Paths.get(url);

        } catch (IllegalArgumentException e) {

            throw new IOException(
                    "Invalid local file path: " + url, e);
        }
    }

    @Override
    public int read(
            byte[] buffer,
            int offset,
            int length) throws IOException {

        ensureOpen();

        if (mode == Mode.WRITE || mode == Mode.APPEND) {
            throw new IOException(
                    "Adapter is not opened for reading");
        }

        int count = file.read(buffer, offset, length);

        if (count == -1) {
            eof = true;
        }

        return count;
    }


    @Override
    public String readText(Path url) throws IOException {

        ensureOpen();

        if (mode == Mode.WRITE || mode == Mode.APPEND) {
            throw new IOException(
                    "Adapter is not opened for reading");
        }

        StringBuilder content = new StringBuilder();

        byte[] buffer = new byte[8192];
        int count;

        while ((count = read(buffer, 0, buffer.length)) != -1) {
            if (count > 0) {
                content.append(
                        new String(
                                buffer,
                                0,
                                count,
                                StandardCharsets.UTF_8
                        )
                );
            }
        }
        return content.toString();
    }



    @Override
    public int write(
            byte[] buffer,
            int offset,
            int length) throws IOException {

        ensureOpen();

        if (mode == Mode.READ) {
            throw new IOException(
                    "Adapter is read-only");
        }

        file.write(buffer, offset, length);

        fileSize = Math.max(fileSize, file.getFilePointer());

        eof = false;

        return length;
    }

    @Override
    public long skip(long bytes) throws IOException {

        ensureOpen();

        if (bytes <= 0) {
            return 0;
        }

        long current = file.getFilePointer();

        long target = Math.min(
                current + bytes,
                file.length());

        file.seek(target);

        eof = target >= file.length();

        return target - current;
    }

    @Override
    public void seek(long position) throws IOException {

        ensureOpen();

        if (position < 0) {
            throw new IOException(
                    "Invalid file position: " + position);
        }

        file.seek(position);

        eof = position >= file.length();
    }

    @Override
    public long getPosition() {

        if (!open) {
            return -1;
        }

        try {
            return file.getFilePointer();
        } catch (IOException e) {
            return -1;
        }
    }

    @Override
    public long getFileSize() {

        if (!open) {
            return -1;
        }

        try {
            return file.length();
        } catch (IOException e) {
            return -1;
        }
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

        if (!open || file == null) {
            throw new IOException(
                    "LocalFileAdapter is not open");
        }
    }

    @Override
    public void close() throws IOException {

        if (file != null) {
            file.close();
            file = null;
        }

        open = false;
        eof = false;
        fileSize = 0;
        url = null;
    }
}