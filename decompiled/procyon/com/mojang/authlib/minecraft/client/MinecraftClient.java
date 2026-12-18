// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.minecraft.client;

import org.slf4j.LoggerFactory;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.IOException;
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.yggdrasil.response.ErrorResponse;
import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import org.apache.commons.io.IOUtils;
import java.nio.charset.StandardCharsets;
import java.net.HttpURLConnection;
import java.net.URL;
import org.apache.commons.lang3.Validate;
import java.net.Proxy;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public class MinecraftClient
{
    private static final Logger LOGGER;
    public static final int CONNECT_TIMEOUT_MS = 5000;
    public static final int READ_TIMEOUT_MS = 5000;
    @Nullable
    private final String accessToken;
    private final Proxy proxy;
    private final ObjectMapper objectMapper;
    
    public MinecraftClient(@Nullable final String accessToken, final Proxy proxy) {
        this.objectMapper = ObjectMapper.create();
        this.accessToken = accessToken;
        this.proxy = Validate.notNull(proxy);
    }
    
    public static MinecraftClient unauthenticated(final Proxy proxy) {
        return new MinecraftClient(null, proxy);
    }
    
    @Nullable
    public <T> T get(final URL url, final Class<T> responseClass) {
        Validate.notNull(url);
        Validate.notNull(responseClass);
        final HttpURLConnection connection = this.createUrlConnection(url);
        if (this.accessToken != null) {
            connection.setRequestProperty("Authorization", "Bearer " + this.accessToken);
        }
        return this.readInputStream(url, responseClass, connection);
    }
    
    @Nullable
    public <T> T post(final URL url, final Class<T> responseClass) {
        Validate.notNull(url);
        Validate.notNull(responseClass);
        final HttpURLConnection connection = this.postInternal(url, new byte[0]);
        return this.readInputStream(url, responseClass, connection);
    }
    
    @Nullable
    public <T> T post(final URL url, final Object body, final Class<T> responseClass) {
        Validate.notNull(url);
        Validate.notNull(body);
        Validate.notNull(responseClass);
        final String bodyAsJson = this.objectMapper.writeValueAsString(body);
        final byte[] postAsBytes = bodyAsJson.getBytes(StandardCharsets.UTF_8);
        final HttpURLConnection connection = this.postInternal(url, postAsBytes);
        return this.readInputStream(url, responseClass, connection);
    }
    
    @Nullable
    private <T> T readInputStream(final URL url, final Class<T> clazz, final HttpURLConnection connection) {
        InputStream inputStream = null;
        try {
            final int status = connection.getResponseCode();
            if (status < 400) {
                inputStream = connection.getInputStream();
                final String result = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
                if (result.isEmpty()) {
                    return null;
                }
                return this.objectMapper.readValue(result, clazz);
            }
            else {
                final String contentType = connection.getContentType();
                inputStream = connection.getErrorStream();
                if (inputStream == null) {
                    throw new MinecraftClientHttpException(status);
                }
                final String result = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
                if (contentType != null && contentType.startsWith("text/html")) {
                    MinecraftClient.LOGGER.error("Got an error with a html body connecting to {}: {}", url.toString(), result);
                    throw new MinecraftClientHttpException(status);
                }
                final ErrorResponse errorResponse = this.objectMapper.readValue(result, ErrorResponse.class);
                throw new MinecraftClientHttpException(status, errorResponse);
            }
        }
        catch (final IOException e) {
            throw new MinecraftClientException(MinecraftClientException.ErrorType.SERVICE_UNAVAILABLE, "Failed to read from " + String.valueOf(url) + " due to " + e.getMessage(), (Throwable)e);
        }
        finally {
            IOUtils.closeQuietly(inputStream);
        }
    }
    
    private HttpURLConnection postInternal(final URL url, final byte[] postAsBytes) {
        final HttpURLConnection connection = this.createUrlConnection(url);
        OutputStream outputStream = null;
        try {
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Content-Length", "" + postAsBytes.length);
            if (this.accessToken != null) {
                connection.setRequestProperty("Authorization", "Bearer " + this.accessToken);
            }
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            outputStream = connection.getOutputStream();
            IOUtils.write(postAsBytes, outputStream);
        }
        catch (final IOException io) {
            throw new MinecraftClientException(MinecraftClientException.ErrorType.SERVICE_UNAVAILABLE, "Failed to POST " + String.valueOf(url), (Throwable)io);
        }
        finally {
            IOUtils.closeQuietly(outputStream);
        }
        return connection;
    }
    
    private HttpURLConnection createUrlConnection(final URL url) {
        try {
            MinecraftClient.LOGGER.debug("Connecting to {}", url);
            final HttpURLConnection connection = (HttpURLConnection)url.openConnection(this.proxy);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setUseCaches(false);
            return connection;
        }
        catch (final IOException io) {
            throw new MinecraftClientException(MinecraftClientException.ErrorType.SERVICE_UNAVAILABLE, "Failed connecting to " + String.valueOf(url), (Throwable)io);
        }
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(MinecraftClient.class);
    }
}
