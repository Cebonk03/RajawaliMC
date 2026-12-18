// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.HashSet;
import java.util.Collection;
import java.util.HashMap;
import io.sentry.util.Platform;
import java.util.concurrent.ConcurrentHashMap;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.CopyOnWriteArrayList;
import io.sentry.transport.NoOpEnvelopeCache;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.transport.NoOpTransportGate;
import java.io.File;
import java.util.Iterator;
import java.util.Locale;
import io.sentry.config.PropertiesProvider;
import java.util.Map;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.HostnameVerifier;
import io.sentry.protocol.SdkVersion;
import io.sentry.cache.IEnvelopeCache;
import io.sentry.transport.ITransportGate;
import org.jetbrains.annotations.Nullable;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import java.util.List;

public class SentryOptions
{
    static final SentryLevel DEFAULT_DIAGNOSTIC_LEVEL;
    private static final String PROXY_PORT_DEFAULT = "80";
    @NotNull
    private final List<EventProcessor> eventProcessors;
    @NotNull
    private final Set<Class<? extends Throwable>> ignoredExceptionsForType;
    @NotNull
    private final List<Integration> integrations;
    @Nullable
    private String dsn;
    private long shutdownTimeout;
    private long flushTimeoutMillis;
    @Nullable
    private Boolean debug;
    private boolean enableNdk;
    @NotNull
    private ILogger logger;
    @NotNull
    private SentryLevel diagnosticLevel;
    @NotNull
    private IEnvelopeReader envelopeReader;
    @NotNull
    private ISerializer serializer;
    @Nullable
    private String sentryClientName;
    @Nullable
    private BeforeSendCallback beforeSend;
    @Nullable
    private BeforeBreadcrumbCallback beforeBreadcrumb;
    @Nullable
    private String cacheDirPath;
    private int maxCacheItems;
    private int maxQueueSize;
    private int maxBreadcrumbs;
    @Nullable
    private String release;
    @Nullable
    private String environment;
    @Nullable
    private Proxy proxy;
    @Nullable
    private Double sampleRate;
    @Nullable
    private Double tracesSampleRate;
    @Nullable
    private TracesSamplerCallback tracesSampler;
    @NotNull
    private final List<String> inAppExcludes;
    @NotNull
    private final List<String> inAppIncludes;
    @NotNull
    private ITransportFactory transportFactory;
    @NotNull
    private ITransportGate transportGate;
    @Nullable
    private String dist;
    private boolean attachThreads;
    private boolean attachStacktrace;
    private boolean enableAutoSessionTracking;
    private long sessionTrackingIntervalMillis;
    @Nullable
    private String distinctId;
    @Nullable
    private String serverName;
    private boolean attachServerName;
    @Nullable
    private Boolean enableUncaughtExceptionHandler;
    @NotNull
    private ISentryExecutorService executorService;
    private int connectionTimeoutMillis;
    private int readTimeoutMillis;
    @NotNull
    private IEnvelopeCache envelopeDiskCache;
    @Nullable
    private SdkVersion sdkVersion;
    private boolean sendDefaultPii;
    @Nullable
    private HostnameVerifier hostnameVerifier;
    @Nullable
    private SSLSocketFactory sslSocketFactory;
    @NotNull
    private final List<IScopeObserver> observers;
    private boolean enableScopeSync;
    private boolean enableExternalConfiguration;
    @NotNull
    private final Map<String, String> tags;
    private long maxAttachmentSize;
    @Nullable
    private Boolean enableDeduplication;
    private int maxSpans;
    private boolean enableShutdownHook;
    @NotNull
    private RequestSize maxRequestBodySize;
    private boolean traceSampling;
    @NotNull
    private final List<String> tracingOrigins;
    @Nullable
    private String proguardUuid;
    
    @NotNull
    public static SentryOptions from(@NotNull final PropertiesProvider propertiesProvider, @NotNull final ILogger logger) {
        final SentryOptions options = new SentryOptions();
        options.setDsn(propertiesProvider.getProperty("dsn"));
        options.setEnvironment(propertiesProvider.getProperty("environment"));
        options.setRelease(propertiesProvider.getProperty("release"));
        options.setDist(propertiesProvider.getProperty("dist"));
        options.setServerName(propertiesProvider.getProperty("servername"));
        options.setEnableUncaughtExceptionHandler(propertiesProvider.getBooleanProperty("uncaught.handler.enabled"));
        options.setTracesSampleRate(propertiesProvider.getDoubleProperty("traces-sample-rate"));
        options.setDebug(propertiesProvider.getBooleanProperty("debug"));
        options.setEnableDeduplication(propertiesProvider.getBooleanProperty("enable-deduplication"));
        final String maxRequestBodySize = propertiesProvider.getProperty("max-request-body-size");
        if (maxRequestBodySize != null) {
            options.setMaxRequestBodySize(RequestSize.valueOf(maxRequestBodySize.toUpperCase(Locale.ROOT)));
        }
        final Map<String, String> tags = propertiesProvider.getMap("tags");
        for (final Map.Entry<String, String> tag : tags.entrySet()) {
            options.setTag(tag.getKey(), tag.getValue());
        }
        final String proxyHost = propertiesProvider.getProperty("proxy.host");
        final String proxyUser = propertiesProvider.getProperty("proxy.user");
        final String proxyPass = propertiesProvider.getProperty("proxy.pass");
        final String proxyPort = propertiesProvider.getProperty("proxy.port", "80");
        if (proxyHost != null) {
            options.setProxy(new Proxy(proxyHost, proxyPort, proxyUser, proxyPass));
        }
        for (final String inAppInclude : propertiesProvider.getList("in-app-includes")) {
            options.addInAppInclude(inAppInclude);
        }
        for (final String inAppExclude : propertiesProvider.getList("in-app-excludes")) {
            options.addInAppExclude(inAppExclude);
        }
        for (final String tracingOrigin : propertiesProvider.getList("tracing-origins")) {
            options.addTracingOrigin(tracingOrigin);
        }
        options.setProguardUuid(propertiesProvider.getProperty("proguard-uuid"));
        for (final String ignoredExceptionType : propertiesProvider.getList("ignored-exceptions-for-type")) {
            try {
                final Class<?> clazz = Class.forName(ignoredExceptionType);
                if (Throwable.class.isAssignableFrom(clazz)) {
                    options.addIgnoredExceptionForType((Class<? extends Throwable>)clazz);
                }
                else {
                    logger.log(SentryLevel.WARNING, "Skipping setting %s as ignored-exception-for-type. Reason: %s does not extend Throwable", ignoredExceptionType, ignoredExceptionType);
                }
            }
            catch (final ClassNotFoundException e) {
                logger.log(SentryLevel.WARNING, "Skipping setting %s as ignored-exception-for-type. Reason: %s class is not found", ignoredExceptionType, ignoredExceptionType);
            }
        }
        return options;
    }
    
    public void addEventProcessor(@NotNull final EventProcessor eventProcessor) {
        this.eventProcessors.add(eventProcessor);
    }
    
    @NotNull
    public List<EventProcessor> getEventProcessors() {
        return this.eventProcessors;
    }
    
    public void addIntegration(@NotNull final Integration integration) {
        this.integrations.add(integration);
    }
    
    @NotNull
    public List<Integration> getIntegrations() {
        return this.integrations;
    }
    
    @Nullable
    public String getDsn() {
        return this.dsn;
    }
    
    public void setDsn(@Nullable final String dsn) {
        this.dsn = dsn;
    }
    
    public boolean isDebug() {
        return Boolean.TRUE.equals(this.debug);
    }
    
    public void setDebug(@Nullable final Boolean debug) {
        this.debug = debug;
    }
    
    @Nullable
    private Boolean getDebug() {
        return this.debug;
    }
    
    @NotNull
    public ILogger getLogger() {
        return this.logger;
    }
    
    public void setLogger(@Nullable final ILogger logger) {
        this.logger = ((logger == null) ? NoOpLogger.getInstance() : new DiagnosticLogger(this, logger));
    }
    
    @NotNull
    public SentryLevel getDiagnosticLevel() {
        return this.diagnosticLevel;
    }
    
    public void setDiagnosticLevel(@Nullable final SentryLevel diagnosticLevel) {
        this.diagnosticLevel = ((diagnosticLevel != null) ? diagnosticLevel : SentryOptions.DEFAULT_DIAGNOSTIC_LEVEL);
    }
    
    @NotNull
    public ISerializer getSerializer() {
        return this.serializer;
    }
    
    public void setSerializer(@Nullable final ISerializer serializer) {
        this.serializer = ((serializer != null) ? serializer : NoOpSerializer.getInstance());
    }
    
    @NotNull
    public IEnvelopeReader getEnvelopeReader() {
        return this.envelopeReader;
    }
    
    public void setEnvelopeReader(@Nullable final IEnvelopeReader envelopeReader) {
        this.envelopeReader = ((envelopeReader != null) ? envelopeReader : NoOpEnvelopeReader.getInstance());
    }
    
    public boolean isEnableNdk() {
        return this.enableNdk;
    }
    
    public void setEnableNdk(final boolean enableNdk) {
        this.enableNdk = enableNdk;
    }
    
    public long getShutdownTimeout() {
        return this.shutdownTimeout;
    }
    
    public void setShutdownTimeout(final long shutdownTimeoutMillis) {
        this.shutdownTimeout = shutdownTimeoutMillis;
    }
    
    @Nullable
    public String getSentryClientName() {
        return this.sentryClientName;
    }
    
    public void setSentryClientName(@Nullable final String sentryClientName) {
        this.sentryClientName = sentryClientName;
    }
    
    @Nullable
    public BeforeSendCallback getBeforeSend() {
        return this.beforeSend;
    }
    
    public void setBeforeSend(@Nullable final BeforeSendCallback beforeSend) {
        this.beforeSend = beforeSend;
    }
    
    @Nullable
    public BeforeBreadcrumbCallback getBeforeBreadcrumb() {
        return this.beforeBreadcrumb;
    }
    
    public void setBeforeBreadcrumb(@Nullable final BeforeBreadcrumbCallback beforeBreadcrumb) {
        this.beforeBreadcrumb = beforeBreadcrumb;
    }
    
    @Nullable
    public String getCacheDirPath() {
        return this.cacheDirPath;
    }
    
    @Nullable
    public String getOutboxPath() {
        if (this.cacheDirPath == null || this.cacheDirPath.isEmpty()) {
            return null;
        }
        return this.cacheDirPath + File.separator + "outbox";
    }
    
    public void setCacheDirPath(@Nullable final String cacheDirPath) {
        this.cacheDirPath = cacheDirPath;
    }
    
    @Deprecated
    public int getCacheDirSize() {
        return this.maxCacheItems;
    }
    
    @Deprecated
    public void setCacheDirSize(final int cacheDirSize) {
        this.maxCacheItems = cacheDirSize;
    }
    
    public int getMaxBreadcrumbs() {
        return this.maxBreadcrumbs;
    }
    
    public void setMaxBreadcrumbs(final int maxBreadcrumbs) {
        this.maxBreadcrumbs = maxBreadcrumbs;
    }
    
    @Nullable
    public String getRelease() {
        return this.release;
    }
    
    public void setRelease(@Nullable final String release) {
        this.release = release;
    }
    
    @Nullable
    public String getEnvironment() {
        return this.environment;
    }
    
    public void setEnvironment(@Nullable final String environment) {
        this.environment = environment;
    }
    
    @Nullable
    public Proxy getProxy() {
        return this.proxy;
    }
    
    public void setProxy(@Nullable final Proxy proxy) {
        this.proxy = proxy;
    }
    
    @Nullable
    public Double getSampleRate() {
        return this.sampleRate;
    }
    
    public void setSampleRate(final Double sampleRate) {
        if (sampleRate != null && (sampleRate > 1.0 || sampleRate <= 0.0)) {
            throw new IllegalArgumentException("The value " + sampleRate + " is not valid. Use null to disable or values > 0.0 and <= 1.0.");
        }
        this.sampleRate = sampleRate;
    }
    
    @Nullable
    public Double getTracesSampleRate() {
        return this.tracesSampleRate;
    }
    
    public void setTracesSampleRate(@Nullable final Double tracesSampleRate) {
        if (tracesSampleRate != null && (tracesSampleRate > 1.0 || tracesSampleRate < 0.0)) {
            throw new IllegalArgumentException("The value " + tracesSampleRate + " is not valid. Use null to disable or values between 0.0 and 1.0.");
        }
        this.tracesSampleRate = tracesSampleRate;
    }
    
    @Nullable
    public TracesSamplerCallback getTracesSampler() {
        return this.tracesSampler;
    }
    
    public void setTracesSampler(@Nullable final TracesSamplerCallback tracesSampler) {
        this.tracesSampler = tracesSampler;
    }
    
    @NotNull
    public List<String> getInAppExcludes() {
        return this.inAppExcludes;
    }
    
    public void addInAppExclude(@NotNull final String exclude) {
        this.inAppExcludes.add(exclude);
    }
    
    @NotNull
    public List<String> getInAppIncludes() {
        return this.inAppIncludes;
    }
    
    public void addInAppInclude(@NotNull final String include) {
        this.inAppIncludes.add(include);
    }
    
    @NotNull
    public ITransportFactory getTransportFactory() {
        return this.transportFactory;
    }
    
    public void setTransportFactory(@Nullable final ITransportFactory transportFactory) {
        this.transportFactory = ((transportFactory != null) ? transportFactory : NoOpTransportFactory.getInstance());
    }
    
    @Nullable
    public String getDist() {
        return this.dist;
    }
    
    public void setDist(@Nullable final String dist) {
        this.dist = dist;
    }
    
    @NotNull
    public ITransportGate getTransportGate() {
        return this.transportGate;
    }
    
    public void setTransportGate(@Nullable final ITransportGate transportGate) {
        this.transportGate = ((transportGate != null) ? transportGate : NoOpTransportGate.getInstance());
    }
    
    public boolean isAttachStacktrace() {
        return this.attachStacktrace;
    }
    
    public void setAttachStacktrace(final boolean attachStacktrace) {
        this.attachStacktrace = attachStacktrace;
    }
    
    public boolean isAttachThreads() {
        return this.attachThreads;
    }
    
    public void setAttachThreads(final boolean attachThreads) {
        this.attachThreads = attachThreads;
    }
    
    public boolean isEnableAutoSessionTracking() {
        return this.enableAutoSessionTracking;
    }
    
    public void setEnableAutoSessionTracking(final boolean enableAutoSessionTracking) {
        this.enableAutoSessionTracking = enableAutoSessionTracking;
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    public boolean isEnableSessionTracking() {
        return this.enableAutoSessionTracking;
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    public void setEnableSessionTracking(final boolean enableSessionTracking) {
        this.setEnableAutoSessionTracking(enableSessionTracking);
    }
    
    @Nullable
    public String getServerName() {
        return this.serverName;
    }
    
    public void setServerName(@Nullable final String serverName) {
        this.serverName = serverName;
    }
    
    public boolean isAttachServerName() {
        return this.attachServerName;
    }
    
    public void setAttachServerName(final boolean attachServerName) {
        this.attachServerName = attachServerName;
    }
    
    public long getSessionTrackingIntervalMillis() {
        return this.sessionTrackingIntervalMillis;
    }
    
    public void setSessionTrackingIntervalMillis(final long sessionTrackingIntervalMillis) {
        this.sessionTrackingIntervalMillis = sessionTrackingIntervalMillis;
    }
    
    @ApiStatus.Internal
    @Nullable
    public String getDistinctId() {
        return this.distinctId;
    }
    
    @ApiStatus.Internal
    public void setDistinctId(@Nullable final String distinctId) {
        this.distinctId = distinctId;
    }
    
    public long getFlushTimeoutMillis() {
        return this.flushTimeoutMillis;
    }
    
    public void setFlushTimeoutMillis(final long flushTimeoutMillis) {
        this.flushTimeoutMillis = flushTimeoutMillis;
    }
    
    public boolean isEnableUncaughtExceptionHandler() {
        return Boolean.TRUE.equals(this.enableUncaughtExceptionHandler);
    }
    
    @Nullable
    public Boolean getEnableUncaughtExceptionHandler() {
        return this.enableUncaughtExceptionHandler;
    }
    
    public void setEnableUncaughtExceptionHandler(@Nullable final Boolean enableUncaughtExceptionHandler) {
        this.enableUncaughtExceptionHandler = enableUncaughtExceptionHandler;
    }
    
    @NotNull
    ISentryExecutorService getExecutorService() {
        return this.executorService;
    }
    
    void setExecutorService(@NotNull final ISentryExecutorService executorService) {
        if (executorService != null) {
            this.executorService = executorService;
        }
    }
    
    public int getConnectionTimeoutMillis() {
        return this.connectionTimeoutMillis;
    }
    
    public void setConnectionTimeoutMillis(final int connectionTimeoutMillis) {
        this.connectionTimeoutMillis = connectionTimeoutMillis;
    }
    
    public int getReadTimeoutMillis() {
        return this.readTimeoutMillis;
    }
    
    public void setReadTimeoutMillis(final int readTimeoutMillis) {
        this.readTimeoutMillis = readTimeoutMillis;
    }
    
    @NotNull
    public IEnvelopeCache getEnvelopeDiskCache() {
        return this.envelopeDiskCache;
    }
    
    public void setEnvelopeDiskCache(@Nullable final IEnvelopeCache envelopeDiskCache) {
        this.envelopeDiskCache = ((envelopeDiskCache != null) ? envelopeDiskCache : NoOpEnvelopeCache.getInstance());
    }
    
    public int getMaxQueueSize() {
        return this.maxQueueSize;
    }
    
    public void setMaxQueueSize(final int maxQueueSize) {
        if (maxQueueSize > 0) {
            this.maxQueueSize = maxQueueSize;
        }
    }
    
    @Nullable
    public SdkVersion getSdkVersion() {
        return this.sdkVersion;
    }
    
    @Nullable
    public SSLSocketFactory getSslSocketFactory() {
        return this.sslSocketFactory;
    }
    
    public void setSslSocketFactory(@Nullable final SSLSocketFactory sslSocketFactory) {
        this.sslSocketFactory = sslSocketFactory;
    }
    
    @Nullable
    public HostnameVerifier getHostnameVerifier() {
        return this.hostnameVerifier;
    }
    
    public void setHostnameVerifier(@Nullable final HostnameVerifier hostnameVerifier) {
        this.hostnameVerifier = hostnameVerifier;
    }
    
    @ApiStatus.Internal
    public void setSdkVersion(@Nullable final SdkVersion sdkVersion) {
        this.sdkVersion = sdkVersion;
    }
    
    public boolean isSendDefaultPii() {
        return this.sendDefaultPii;
    }
    
    public void setSendDefaultPii(final boolean sendDefaultPii) {
        this.sendDefaultPii = sendDefaultPii;
    }
    
    public void addScopeObserver(@NotNull final IScopeObserver observer) {
        this.observers.add(observer);
    }
    
    @NotNull
    List<IScopeObserver> getScopeObservers() {
        return this.observers;
    }
    
    public boolean isEnableScopeSync() {
        return this.enableScopeSync;
    }
    
    public void setEnableScopeSync(final boolean enableScopeSync) {
        this.enableScopeSync = enableScopeSync;
    }
    
    public boolean isEnableExternalConfiguration() {
        return this.enableExternalConfiguration;
    }
    
    public void setEnableExternalConfiguration(final boolean enableExternalConfiguration) {
        this.enableExternalConfiguration = enableExternalConfiguration;
    }
    
    @NotNull
    public Map<String, String> getTags() {
        return this.tags;
    }
    
    public void setTag(@NotNull final String key, @NotNull final String value) {
        this.tags.put(key, value);
    }
    
    public long getMaxAttachmentSize() {
        return this.maxAttachmentSize;
    }
    
    public void setMaxAttachmentSize(final long maxAttachmentSize) {
        this.maxAttachmentSize = maxAttachmentSize;
    }
    
    public boolean isEnableDeduplication() {
        return Boolean.TRUE.equals(this.enableDeduplication);
    }
    
    @Nullable
    private Boolean getEnableDeduplication() {
        return this.enableDeduplication;
    }
    
    public void setEnableDeduplication(@Nullable final Boolean enableDeduplication) {
        this.enableDeduplication = enableDeduplication;
    }
    
    public boolean isTracingEnabled() {
        return this.getTracesSampleRate() != null || this.getTracesSampler() != null;
    }
    
    @NotNull
    public Set<Class<? extends Throwable>> getIgnoredExceptionsForType() {
        return this.ignoredExceptionsForType;
    }
    
    public void addIgnoredExceptionForType(@NotNull final Class<? extends Throwable> exceptionType) {
        this.ignoredExceptionsForType.add(exceptionType);
    }
    
    boolean containsIgnoredExceptionForType(@NotNull final Throwable throwable) {
        return this.ignoredExceptionsForType.contains(throwable.getClass());
    }
    
    @ApiStatus.Experimental
    public int getMaxSpans() {
        return this.maxSpans;
    }
    
    @ApiStatus.Experimental
    public void setMaxSpans(final int maxSpans) {
        this.maxSpans = maxSpans;
    }
    
    public boolean isEnableShutdownHook() {
        return this.enableShutdownHook;
    }
    
    public void setEnableShutdownHook(final boolean enableShutdownHook) {
        this.enableShutdownHook = enableShutdownHook;
    }
    
    public int getMaxCacheItems() {
        return this.maxCacheItems;
    }
    
    public void setMaxCacheItems(final int maxCacheItems) {
        this.maxCacheItems = maxCacheItems;
    }
    
    @NotNull
    public RequestSize getMaxRequestBodySize() {
        return this.maxRequestBodySize;
    }
    
    public void setMaxRequestBodySize(@NotNull final RequestSize maxRequestBodySize) {
        this.maxRequestBodySize = maxRequestBodySize;
    }
    
    @ApiStatus.Experimental
    public boolean isTraceSampling() {
        return this.traceSampling;
    }
    
    @ApiStatus.Experimental
    public void setTraceSampling(final boolean traceSampling) {
        this.traceSampling = traceSampling;
    }
    
    @NotNull
    public List<String> getTracingOrigins() {
        return this.tracingOrigins;
    }
    
    public void addTracingOrigin(@NotNull final String tracingOrigin) {
        this.tracingOrigins.add(tracingOrigin);
    }
    
    @Nullable
    public String getProguardUuid() {
        return this.proguardUuid;
    }
    
    public void setProguardUuid(@Nullable final String proguardUuid) {
        this.proguardUuid = proguardUuid;
    }
    
    @NotNull
    static SentryOptions empty() {
        return new SentryOptions(true);
    }
    
    public SentryOptions() {
        this(false);
    }
    
    private SentryOptions(final boolean empty) {
        this.eventProcessors = new CopyOnWriteArrayList<EventProcessor>();
        this.ignoredExceptionsForType = new CopyOnWriteArraySet<Class<? extends Throwable>>();
        this.integrations = new CopyOnWriteArrayList<Integration>();
        this.shutdownTimeout = 2000L;
        this.flushTimeoutMillis = 15000L;
        this.enableNdk = true;
        this.logger = NoOpLogger.getInstance();
        this.diagnosticLevel = SentryOptions.DEFAULT_DIAGNOSTIC_LEVEL;
        this.envelopeReader = new EnvelopeReader();
        this.serializer = new GsonSerializer(this);
        this.maxCacheItems = 30;
        this.maxQueueSize = this.maxCacheItems;
        this.maxBreadcrumbs = 100;
        this.inAppExcludes = new CopyOnWriteArrayList<String>();
        this.inAppIncludes = new CopyOnWriteArrayList<String>();
        this.transportFactory = NoOpTransportFactory.getInstance();
        this.transportGate = NoOpTransportGate.getInstance();
        this.attachStacktrace = true;
        this.enableAutoSessionTracking = true;
        this.sessionTrackingIntervalMillis = 30000L;
        this.attachServerName = true;
        this.enableUncaughtExceptionHandler = true;
        this.executorService = NoOpSentryExecutorService.getInstance();
        this.connectionTimeoutMillis = 5000;
        this.readTimeoutMillis = 5000;
        this.envelopeDiskCache = NoOpEnvelopeCache.getInstance();
        this.sendDefaultPii = false;
        this.observers = new ArrayList<IScopeObserver>();
        this.tags = new ConcurrentHashMap<String, String>();
        this.maxAttachmentSize = 20971520L;
        this.enableDeduplication = true;
        this.maxSpans = 1000;
        this.enableShutdownHook = true;
        this.maxRequestBodySize = RequestSize.NONE;
        this.tracingOrigins = new CopyOnWriteArrayList<String>();
        if (!empty) {
            this.executorService = new SentryExecutorService();
            this.integrations.add(new UncaughtExceptionHandlerIntegration());
            this.integrations.add(new ShutdownHookIntegration());
            this.eventProcessors.add(new MainEventProcessor(this));
            this.eventProcessors.add(new DuplicateEventDetectionEventProcessor(this));
            if (Platform.isJvm()) {
                this.eventProcessors.add(new SentryRuntimeEventProcessor());
            }
            this.setSentryClientName("sentry.java/5.4.0");
            this.setSdkVersion(this.createSdkVersion());
        }
    }
    
    void merge(@NotNull final SentryOptions options) {
        if (options.getDsn() != null) {
            this.setDsn(options.getDsn());
        }
        if (options.getEnvironment() != null) {
            this.setEnvironment(options.getEnvironment());
        }
        if (options.getRelease() != null) {
            this.setRelease(options.getRelease());
        }
        if (options.getDist() != null) {
            this.setDist(options.getDist());
        }
        if (options.getServerName() != null) {
            this.setServerName(options.getServerName());
        }
        if (options.getProxy() != null) {
            this.setProxy(options.getProxy());
        }
        if (options.getEnableUncaughtExceptionHandler() != null) {
            this.setEnableUncaughtExceptionHandler(options.getEnableUncaughtExceptionHandler());
        }
        if (options.getTracesSampleRate() != null) {
            this.setTracesSampleRate(options.getTracesSampleRate());
        }
        if (options.getDebug() != null) {
            this.setDebug(options.getDebug());
        }
        if (options.getEnableDeduplication() != null) {
            this.setEnableDeduplication(options.getEnableDeduplication());
        }
        final Map<String, String> tags = new HashMap<String, String>(options.getTags());
        for (final Map.Entry<String, String> tag : tags.entrySet()) {
            this.tags.put(tag.getKey(), tag.getValue());
        }
        final List<String> inAppIncludes = new ArrayList<String>(options.getInAppIncludes());
        for (final String inAppInclude : inAppIncludes) {
            this.addInAppInclude(inAppInclude);
        }
        final List<String> inAppExcludes = new ArrayList<String>(options.getInAppExcludes());
        for (final String inAppExclude : inAppExcludes) {
            this.addInAppExclude(inAppExclude);
        }
        for (final Class<? extends Throwable> exceptionType : new HashSet(options.getIgnoredExceptionsForType())) {
            this.addIgnoredExceptionForType(exceptionType);
        }
        final List<String> tracingOrigins = new ArrayList<String>(options.getTracingOrigins());
        for (final String tracingOrigin : tracingOrigins) {
            this.addTracingOrigin(tracingOrigin);
        }
        if (options.getProguardUuid() != null) {
            this.setProguardUuid(options.getProguardUuid());
        }
    }
    
    @NotNull
    private SdkVersion createSdkVersion() {
        final String version = "5.4.0";
        final SdkVersion sdkVersion = new SdkVersion("sentry.java", "5.4.0");
        sdkVersion.setVersion("5.4.0");
        sdkVersion.addPackage("maven:io.sentry:sentry", "5.4.0");
        return sdkVersion;
    }
    
    static {
        DEFAULT_DIAGNOSTIC_LEVEL = SentryLevel.DEBUG;
    }
    
    public static final class Proxy
    {
        @Nullable
        private String host;
        @Nullable
        private String port;
        @Nullable
        private String user;
        @Nullable
        private String pass;
        
        public Proxy(@Nullable final String host, @Nullable final String port, @Nullable final String user, @Nullable final String pass) {
            this.host = host;
            this.port = port;
            this.user = user;
            this.pass = pass;
        }
        
        public Proxy() {
            this(null, null, null, null);
        }
        
        public Proxy(@Nullable final String host, @Nullable final String port) {
            this(host, port, null, null);
        }
        
        @Nullable
        public String getHost() {
            return this.host;
        }
        
        public void setHost(@Nullable final String host) {
            this.host = host;
        }
        
        @Nullable
        public String getPort() {
            return this.port;
        }
        
        public void setPort(@Nullable final String port) {
            this.port = port;
        }
        
        @Nullable
        public String getUser() {
            return this.user;
        }
        
        public void setUser(@Nullable final String user) {
            this.user = user;
        }
        
        @Nullable
        public String getPass() {
            return this.pass;
        }
        
        public void setPass(@Nullable final String pass) {
            this.pass = pass;
        }
    }
    
    public enum RequestSize
    {
        NONE, 
        SMALL, 
        MEDIUM, 
        ALWAYS;
    }
    
    public interface TracesSamplerCallback
    {
        @Nullable
        Double sample(@NotNull final SamplingContext p0);
    }
    
    public interface BeforeBreadcrumbCallback
    {
        @Nullable
        Breadcrumb execute(@NotNull final Breadcrumb p0, @Nullable final Object p1);
    }
    
    public interface BeforeSendCallback
    {
        @Nullable
        SentryEvent execute(@NotNull final SentryEvent p0, @Nullable final Object p1);
    }
}
