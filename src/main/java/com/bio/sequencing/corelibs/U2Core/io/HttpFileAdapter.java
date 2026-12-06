package com.bio.sequencing.corelibs.U2Core.io;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.OptionalLong;

public class HttpFileAdapter implements IOAdapter {

    private final HttpClient httpClient;

    private InputStream inputStream;

    private String url;

    private long fileSize = -1;

    private long bytesRead = 0;

    private boolean eof = false;

    private boolean open = false;

    public HttpFileAdapter() {

        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).followRedirects(HttpClient.Redirect.NORMAL).build();
    }

    @Override
    public boolean open(String url) throws IOException {

        close();

        URI uri;

        try {
            uri = URI.create(url);

        } catch (IllegalArgumentException e) {

            throw new IOException("Invalid HTTP URL: " + url, e);
        }

        String scheme = uri.getScheme();

        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {

            throw new IOException("Unsupported URL protocol: " + scheme);
        }

        HttpRequest request = HttpRequest.newBuilder().uri(uri).timeout(Duration.ofMinutes(5)).GET().header("Accept", "*/*").build();

        try {

            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());

            int status = response.statusCode();

            if (status < 200 || status >= 300) {

                response.body().close();

                throw new IOException("HTTP request failed. Status: " + status);
            }

            this.inputStream = response.body();

            this.url = url;

            this.fileSize = getContentLength(response);

            this.bytesRead = 0;

            this.eof = false;

            this.open = true;

            return true;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IOException("HTTP request interrupted", e);
        }
    }

    private long getContentLength(HttpResponse<?> response) {

        OptionalLong length = response.headers().firstValueAsLong("Content-Length");

        return length.orElse(-1);
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {

        if (!open) {
            throw new IOException("HTTP adapter is not open");
        }

        if (buffer == null) {
            throw new NullPointerException("buffer");
        }

        if (offset < 0 || length < 0 || length > buffer.length - offset) {

            throw new IndexOutOfBoundsException();
        }

        if (length == 0) {
            return 0;
        }

        int count = inputStream.read(buffer, offset, length);

        if (count == -1) {

            eof = true;

            return -1;
        }

        bytesRead += count;

        return count;
    }

    @Override
    public int write(byte[] buffer, int offset, int length) throws IOException {
        return 0;
    }

    @Override
    public long skip(long bytes) throws IOException {

        if (!open) {
            throw new IOException("HTTP adapter is not open");
        }

        long skipped = inputStream.skip(bytes);

        bytesRead += skipped;

        return skipped;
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
    public void seek(long position) throws IOException {

    }

    @Override
    public long getPosition() {
        return 0;
    }

    @Override
    public long getFileSize() {
        return fileSize;
    }

    public long getBytesRead() {
        return bytesRead;
    }

    @Override
    public String getUrl() {
        return url;
    }

    @Override
    public void close() throws IOException {

        if (inputStream != null) {

            inputStream.close();

            inputStream = null;
        }

        open = false;
        eof = false;
        bytesRead = 0;
        fileSize = -1;
        url = null;
    }
}