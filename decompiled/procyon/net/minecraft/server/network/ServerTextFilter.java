// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import net.minecraft.util.Util;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import net.minecraft.util.thread.ConsecutiveExecutor;
import com.mojang.logging.LogUtils;
import net.minecraft.SharedConstants;
import com.google.gson.JsonElement;
import com.google.gson.internal.Streams;
import java.io.Writer;
import com.google.gson.stream.JsonWriter;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.io.Reader;
import net.minecraft.util.LenientJsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.network.chat.FilterMask;
import com.google.gson.JsonArray;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import com.mojang.authlib.GameProfile;
import net.minecraft.util.StringUtil;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.util.GsonHelper;
import java.net.MalformedURLException;
import com.google.gson.JsonObject;
import java.net.URI;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.net.URL;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;

public abstract class ServerTextFilter implements AutoCloseable
{
    protected static final Logger LOGGER;
    private static final AtomicInteger WORKER_COUNT;
    private static final ThreadFactory THREAD_FACTORY;
    private final URL chatEndpoint;
    private final MessageEncoder chatEncoder;
    final IgnoreStrategy chatIgnoreStrategy;
    final ExecutorService workerPool;
    
    protected static ExecutorService createWorkerPool(final int size) {
        return Executors.newFixedThreadPool(size, ServerTextFilter.THREAD_FACTORY);
    }
    
    protected ServerTextFilter(final URL chatEndpoint, final MessageEncoder chatEncoder, final IgnoreStrategy chatIgnoreStrategy, final ExecutorService workerPool) {
        this.chatIgnoreStrategy = chatIgnoreStrategy;
        this.workerPool = workerPool;
        this.chatEndpoint = chatEndpoint;
        this.chatEncoder = chatEncoder;
    }
    
    protected static URL getEndpoint(final URI apiServer, final JsonObject json, final String key, final String fallback) throws MalformedURLException {
        final String endpointFromConfig = getEndpointFromConfig(json, key, fallback);
        return apiServer.resolve("/" + endpointFromConfig).toURL();
    }
    
    protected static String getEndpointFromConfig(final JsonObject json, final String key, final String fallback) {
        return (json != null) ? GsonHelper.getAsString(json, key, fallback) : fallback;
    }
    
    public static ServerTextFilter createFromConfig(final DedicatedServerProperties config) {
        final String string = config.textFilteringConfig;
        if (StringUtil.isBlank(string)) {
            return null;
        }
        return switch (config.textFilteringVersion) {
            case 0 -> LegacyTextFilter.createTextFilterFromConfig(string);
            case 1 -> PlayerSafetyServiceTextFilter.createTextFilterFromConfig(string);
            default -> {
                ServerTextFilter.LOGGER.warn("Could not create text filter - unsupported text filtering version used");
                yield null;
            }
        };
    }
    
    protected CompletableFuture<FilteredText> requestMessageProcessing(final GameProfile profile, final String filter, final IgnoreStrategy chatIgnoreStrategy, final Executor streamExecutor) {
        return filter.isEmpty() ? CompletableFuture.completedFuture(FilteredText.EMPTY) : CompletableFuture.supplyAsync(() -> {
            final JsonObject jsonObject = this.chatEncoder.encode(profile, filter);
            try {
                final JsonObject jsonObject2 = this.processRequestResponse(jsonObject, this.chatEndpoint);
                return this.filterText(filter, chatIgnoreStrategy, jsonObject2);
            }
            catch (final Exception var6) {
                ServerTextFilter.LOGGER.warn("Failed to validate message '{}'", filter, var6);
                return FilteredText.fullyFiltered(filter);
            }
        }, streamExecutor);
    }
    
    protected abstract FilteredText filterText(final String p0, final IgnoreStrategy p1, final JsonObject p2);
    
    protected FilterMask parseMask(final String text, final JsonArray hashes, final IgnoreStrategy ignoreStrategy) {
        if (hashes.isEmpty()) {
            return FilterMask.PASS_THROUGH;
        }
        if (ignoreStrategy.shouldIgnore(text, hashes.size())) {
            return FilterMask.FULLY_FILTERED;
        }
        final FilterMask filterMask = new FilterMask(text.length());
        for (int i = 0; i < hashes.size(); ++i) {
            filterMask.setFiltered(hashes.get(i).getAsInt());
        }
        return filterMask;
    }
    
    @Override
    public void close() {
        this.workerPool.shutdownNow();
    }
    
    protected void drainStream(final InputStream stream) throws IOException {
        final byte[] bytes = new byte[1024];
        while (stream.read(bytes) != -1) {}
    }
    
    private JsonObject processRequestResponse(final JsonObject request, final URL endpoint) throws IOException {
        final HttpURLConnection httpUrlConnection = this.makeRequest(request, endpoint);
        JsonObject var5;
        try (final InputStream inputStream = httpUrlConnection.getInputStream()) {
            if (httpUrlConnection.getResponseCode() == 204) {
                final JsonObject jsonObject = new JsonObject();
                if (inputStream != null) {
                    inputStream.close();
                }
                return jsonObject;
            }
            try {
                var5 = LenientJsonParser.parse(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).getAsJsonObject();
            }
            finally {
                this.drainStream(inputStream);
            }
        }
        return var5;
    }
    
    protected HttpURLConnection makeRequest(final JsonObject request, final URL endpoint) throws IOException {
        final HttpURLConnection urlConnection = this.getURLConnection(endpoint);
        this.setAuthorizationProperty(urlConnection);
        final OutputStreamWriter outputStreamWriter = new OutputStreamWriter(urlConnection.getOutputStream(), StandardCharsets.UTF_8);
        try (final JsonWriter jsonWriter = new JsonWriter(outputStreamWriter)) {
            Streams.write(request, jsonWriter);
        }
        catch (final Throwable var11) {
            try {
                outputStreamWriter.close();
            }
            catch (final Throwable var12) {
                var11.addSuppressed(var12);
            }
            throw var11;
        }
        outputStreamWriter.close();
        final int responseCode = urlConnection.getResponseCode();
        if (responseCode >= 200 && responseCode < 300) {
            return urlConnection;
        }
        throw new RequestFailedException(responseCode + " " + urlConnection.getResponseMessage());
    }
    
    protected abstract void setAuthorizationProperty(final HttpURLConnection p0);
    
    protected int connectionReadTimeout() {
        return 2000;
    }
    
    protected HttpURLConnection getURLConnection(final URL url) throws IOException {
        final HttpURLConnection httpUrlConnection = (HttpURLConnection)url.openConnection();
        httpUrlConnection.setConnectTimeout(15000);
        httpUrlConnection.setReadTimeout(this.connectionReadTimeout());
        httpUrlConnection.setUseCaches(false);
        httpUrlConnection.setDoOutput(true);
        httpUrlConnection.setDoInput(true);
        httpUrlConnection.setRequestMethod("POST");
        httpUrlConnection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        httpUrlConnection.setRequestProperty("Accept", "application/json");
        httpUrlConnection.setRequestProperty("User-Agent", "Minecraft server" + SharedConstants.getCurrentVersion().name());
        return httpUrlConnection;
    }
    
    public TextFilter createContext(final GameProfile profile) {
        return new PlayerContext(profile);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        WORKER_COUNT = new AtomicInteger(1);
        THREAD_FACTORY = (runnable -> {
            final Thread thread = new Thread(runnable);
            thread.setName("Chat-Filter-Worker-" + ServerTextFilter.WORKER_COUNT.getAndIncrement());
            return thread;
        });
    }
    
    @FunctionalInterface
    public interface IgnoreStrategy
    {
        public static final IgnoreStrategy NEVER_IGNORE = (text, numHashes) -> false;
        public static final IgnoreStrategy IGNORE_FULLY_FILTERED = (text, numHashes) -> text.length() == numHashes;
        
        default IgnoreStrategy ignoreOverThreshold(final int threshold) {
            return (text, numHashes) -> numHashes >= threshold;
        }
        
        default IgnoreStrategy select(final int threshold) {
            return switch (threshold) {
                case -1 -> IgnoreStrategy.NEVER_IGNORE;
                case 0 -> IgnoreStrategy.IGNORE_FULLY_FILTERED;
                default -> ignoreOverThreshold(threshold);
            };
        }
        
        boolean shouldIgnore(final String p0, final int p1);
    }
    
    protected class PlayerContext implements TextFilter
    {
        protected final GameProfile profile;
        protected final Executor streamExecutor;
        
        protected PlayerContext(final GameProfile profile) {
            this.profile = profile;
            final ConsecutiveExecutor obj;
            final ConsecutiveExecutor consecutiveExecutor = obj = new ConsecutiveExecutor((Executor)ServerTextFilter.this.workerPool, "chat stream for " + profile.name());
            Objects.requireNonNull(obj);
            this.streamExecutor = obj::schedule;
        }
        
        @Override
        public CompletableFuture<List<FilteredText>> processMessageBundle(final List<String> texts) {
            final List<CompletableFuture<FilteredText>> list = texts.stream().map(string -> ServerTextFilter.this.requestMessageProcessing(this.profile, string, ServerTextFilter.this.chatIgnoreStrategy, this.streamExecutor)).collect((Collector<? super Object, ?, List<CompletableFuture<FilteredText>>>)ImmutableList.toImmutableList());
            return (CompletableFuture<List<FilteredText>>)Util.sequenceFailFast((List<? extends CompletableFuture<?>>)list).exceptionally(throwable -> ImmutableList.of());
        }
        
        @Override
        public CompletableFuture<FilteredText> processStreamMessage(final String text) {
            return ServerTextFilter.this.requestMessageProcessing(this.profile, text, ServerTextFilter.this.chatIgnoreStrategy, this.streamExecutor);
        }
    }
    
    protected static class RequestFailedException extends RuntimeException
    {
        protected RequestFailedException(final String message) {
            super(message);
        }
    }
    
    @FunctionalInterface
    protected interface MessageEncoder
    {
        JsonObject encode(final GameProfile p0, final String p1);
    }
}
