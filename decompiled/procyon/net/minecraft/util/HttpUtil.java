// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.net.ServerSocket;
import java.nio.file.StandardOpenOption;
import java.nio.file.LinkOption;
import java.io.OutputStream;
import com.google.common.hash.Hasher;
import java.nio.file.OpenOption;
import com.google.common.hash.PrimitiveSink;
import com.google.common.hash.Funnels;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.io.InputStream;
import org.apache.commons.io.IOUtils;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.OptionalLong;
import java.util.function.BiConsumer;
import java.util.Objects;
import java.net.HttpURLConnection;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.io.IOException;
import java.net.Proxy;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import java.util.Map;
import java.net.URL;
import java.nio.file.Path;
import org.slf4j.Logger;

public class HttpUtil
{
    private static final Logger LOGGER;
    
    private HttpUtil() {
    }
    
    public static Path downloadFile(final Path saveFile, final URL url, final Map<String, String> requestProperties, final HashFunction hashFunction, final HashCode hash, final int maxSize, final Proxy proxy, final DownloadProgressListener progressListener) {
        HttpURLConnection httpUrlConnection = null;
        InputStream inputStream = null;
        progressListener.requestStart();
        Path hashCode2 = null;
        Label_0136: {
            if (hash != null) {
                final Path path = cachedFilePath(saveFile, hash);
                try {
                    if (checkExistingFile(path, hashFunction, hash)) {
                        HttpUtil.LOGGER.info("Returning cached file since actual hash matches requested");
                        progressListener.requestFinished(true);
                        updateModificationTime(path);
                        return path;
                    }
                }
                catch (final IOException var35) {
                    HttpUtil.LOGGER.warn("Failed to check cached file {}", path, var35);
                }
                try {
                    HttpUtil.LOGGER.warn("Existing file {} not found or had mismatched hash", path);
                    Files.deleteIfExists(path);
                    break Label_0136;
                }
                catch (final IOException var36) {
                    progressListener.requestFinished(false);
                    throw new UncheckedIOException("Failed to remove existing file " + String.valueOf(path), var36);
                }
            }
            final Path path = null;
            try {
                httpUrlConnection = (HttpURLConnection)url.openConnection(proxy);
                httpUrlConnection.setInstanceFollowRedirects(true);
                final HttpURLConnection obj = httpUrlConnection;
                Objects.requireNonNull(obj);
                requestProperties.forEach(obj::setRequestProperty);
                inputStream = httpUrlConnection.getInputStream();
                final long contentLengthLong = httpUrlConnection.getContentLengthLong();
                final OptionalLong optionalLong = (contentLengthLong != -1L) ? OptionalLong.of(contentLengthLong) : OptionalLong.empty();
                FileUtil.createDirectoriesSafe(saveFile);
                progressListener.downloadStart(optionalLong);
                if (optionalLong.isPresent() && optionalLong.getAsLong() > maxSize) {
                    throw new IOException("Filesize is bigger than maximum allowed (file is " + String.valueOf(optionalLong) + ", limit is " + maxSize);
                }
                if (path == null) {
                    final Path path2 = Files.createTempFile(saveFile, "download", ".tmp", (FileAttribute<?>[])new FileAttribute[0]);
                    try {
                        final HashCode hashCode1x = downloadAndHash(hashFunction, maxSize, progressListener, inputStream, path2);
                        final Path path3 = cachedFilePath(saveFile, hashCode1x);
                        if (!checkExistingFile(path3, hashFunction, hashCode1x)) {
                            Files.move(path2, path3, StandardCopyOption.REPLACE_EXISTING);
                        }
                        else {
                            updateModificationTime(path3);
                        }
                        progressListener.requestFinished(true);
                        return path3;
                    }
                    finally {
                        Files.deleteIfExists(path2);
                    }
                }
                final HashCode hashCode = downloadAndHash(hashFunction, maxSize, progressListener, inputStream, path);
                if (!hashCode.equals(hash)) {
                    throw new IOException("Hash of downloaded file (" + String.valueOf(hashCode) + ") did not match requested (" + String.valueOf(hash));
                }
                progressListener.requestFinished(true);
                hashCode2 = path;
            }
            catch (final Throwable var37) {
                if (httpUrlConnection != null) {
                    final InputStream errorStream = httpUrlConnection.getErrorStream();
                    if (errorStream != null) {
                        try {
                            HttpUtil.LOGGER.error("HTTP response error: {}", IOUtils.toString(errorStream, StandardCharsets.UTF_8));
                        }
                        catch (final Exception var38) {
                            HttpUtil.LOGGER.error("Failed to read response from server");
                        }
                    }
                }
                progressListener.requestFinished(false);
                throw new IllegalStateException("Failed to download file " + String.valueOf(url), var37);
            }
            finally {
                IOUtils.closeQuietly(inputStream);
            }
        }
        return hashCode2;
    }
    
    private static void updateModificationTime(final Path path) {
        try {
            Files.setLastModifiedTime(path, FileTime.from(Instant.now()));
        }
        catch (final IOException var2) {
            HttpUtil.LOGGER.warn("Failed to update modification time of {}", path, var2);
        }
    }
    
    private static HashCode hashFile(final Path path, final HashFunction hashFunction) throws IOException {
        final Hasher hasher = hashFunction.newHasher();
        try (final OutputStream outputStream = Funnels.asOutputStream(hasher);
             final InputStream inputStream = Files.newInputStream(path, new OpenOption[0])) {
            inputStream.transferTo(outputStream);
        }
        return hasher.hash();
    }
    
    private static boolean checkExistingFile(final Path path, final HashFunction hashFunction, final HashCode expectedHash) throws IOException {
        if (Files.exists(path, new LinkOption[0])) {
            final HashCode hashCode = hashFile(path, hashFunction);
            if (hashCode.equals(expectedHash)) {
                return true;
            }
            HttpUtil.LOGGER.warn("Mismatched hash of file {}, expected {} but found {}", path, expectedHash, hashCode);
        }
        return false;
    }
    
    private static Path cachedFilePath(final Path path, final HashCode hash) {
        return path.resolve(hash.toString());
    }
    
    private static HashCode downloadAndHash(final HashFunction hashFunction, final int maxSize, final DownloadProgressListener progressListener, final InputStream stream, final Path outputPath) throws IOException {
        HashCode var11;
        try (final OutputStream outputStream = Files.newOutputStream(outputPath, StandardOpenOption.CREATE)) {
            final Hasher hasher = hashFunction.newHasher();
            final byte[] bytes = new byte[8196];
            long l = 0L;
            int i;
            while ((i = stream.read(bytes)) >= 0) {
                l += i;
                progressListener.downloadedBytes(l);
                if (l > maxSize) {
                    throw new IOException("Filesize was bigger than maximum allowed (got >= " + l + ", limit was " + maxSize);
                }
                if (Thread.interrupted()) {
                    HttpUtil.LOGGER.error("INTERRUPTED");
                    throw new IOException("Download interrupted");
                }
                outputStream.write(bytes, 0, i);
                hasher.putBytes(bytes, 0, i);
            }
            var11 = hasher.hash();
        }
        return var11;
    }
    
    public static int getAvailablePort() {
        try {
            int var1;
            try (final ServerSocket serverSocket = new ServerSocket(0)) {
                var1 = serverSocket.getLocalPort();
            }
            return var1;
        }
        catch (final IOException var2) {
            return 25564;
        }
    }
    
    public static boolean isPortAvailable(final int port) {
        if (port >= 0 && port <= 65535) {
            try {
                boolean var2;
                try (final ServerSocket serverSocket = new ServerSocket(port)) {
                    var2 = (serverSocket.getLocalPort() == port);
                }
                return var2;
            }
            catch (final IOException var3) {
                return false;
            }
        }
        return false;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public interface DownloadProgressListener
    {
        void requestStart();
        
        void downloadStart(final OptionalLong p0);
        
        void downloadedBytes(final long p0);
        
        void requestFinished(final boolean p0);
    }
}
