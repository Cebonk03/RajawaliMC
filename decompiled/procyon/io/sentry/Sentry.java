// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Date;
import java.util.List;
import io.sentry.protocol.User;
import org.jetbrains.annotations.Nullable;
import io.sentry.protocol.SentryId;
import io.sentry.cache.EnvelopeCache;
import java.io.File;
import io.sentry.config.PropertiesProviderFactory;
import java.util.Iterator;
import java.lang.reflect.InvocationTargetException;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public final class Sentry
{
    @NotNull
    private static final ThreadLocal<IHub> currentHub;
    @NotNull
    private static volatile IHub mainHub;
    private static final boolean GLOBAL_HUB_DEFAULT_MODE = false;
    private static volatile boolean globalHubMode;
    
    private Sentry() {
    }
    
    @ApiStatus.Internal
    @NotNull
    public static IHub getCurrentHub() {
        if (Sentry.globalHubMode) {
            return Sentry.mainHub;
        }
        IHub hub = Sentry.currentHub.get();
        if (hub == null) {
            hub = Sentry.mainHub.clone();
            Sentry.currentHub.set(hub);
        }
        return hub;
    }
    
    @ApiStatus.Internal
    public static void setCurrentHub(@NotNull final IHub hub) {
        Sentry.currentHub.set(hub);
    }
    
    public static boolean isEnabled() {
        return getCurrentHub().isEnabled();
    }
    
    public static void init() {
        init(options -> options.setEnableExternalConfiguration(true), false);
    }
    
    public static void init(@NotNull final String dsn) {
        init(options -> options.setDsn(dsn));
    }
    
    public static <T extends SentryOptions> void init(@NotNull final OptionsContainer<T> clazz, @NotNull final OptionsConfiguration<T> optionsConfiguration) throws IllegalAccessException, InstantiationException, NoSuchMethodException, InvocationTargetException {
        init(clazz, optionsConfiguration, false);
    }
    
    public static <T extends SentryOptions> void init(@NotNull final OptionsContainer<T> clazz, @NotNull final OptionsConfiguration<T> optionsConfiguration, final boolean globalHubMode) throws IllegalAccessException, InstantiationException, NoSuchMethodException, InvocationTargetException {
        final T options = clazz.createInstance();
        optionsConfiguration.configure(options);
        init(options, globalHubMode);
    }
    
    public static void init(@NotNull final OptionsConfiguration<SentryOptions> optionsConfiguration) {
        init(optionsConfiguration, false);
    }
    
    public static void init(@NotNull final OptionsConfiguration<SentryOptions> optionsConfiguration, final boolean globalHubMode) {
        final SentryOptions options = new SentryOptions();
        optionsConfiguration.configure(options);
        init(options, globalHubMode);
    }
    
    @ApiStatus.Internal
    public static void init(@NotNull final SentryOptions options) {
        init(options, false);
    }
    
    private static synchronized void init(@NotNull final SentryOptions options, final boolean globalHubMode) {
        if (isEnabled()) {
            options.getLogger().log(SentryLevel.WARNING, "Sentry has been already initialized. Previous configuration will be overwritten.", new Object[0]);
        }
        if (!initConfigurations(options)) {
            return;
        }
        options.getLogger().log(SentryLevel.INFO, "GlobalHubMode: '%s'", String.valueOf(globalHubMode));
        Sentry.globalHubMode = globalHubMode;
        final IHub hub = getCurrentHub();
        Sentry.mainHub = new Hub(options);
        Sentry.currentHub.set(Sentry.mainHub);
        hub.close();
        for (final Integration integration : options.getIntegrations()) {
            integration.register(HubAdapter.getInstance(), options);
        }
    }
    
    private static boolean initConfigurations(@NotNull final SentryOptions options) {
        if (options.isEnableExternalConfiguration()) {
            options.merge(SentryOptions.from(PropertiesProviderFactory.create(), options.getLogger()));
        }
        final String dsn = options.getDsn();
        if (dsn == null) {
            throw new IllegalArgumentException("DSN is required. Use empty string to disable SDK.");
        }
        if (dsn.isEmpty()) {
            close();
            return false;
        }
        final Dsn parsedDsn = new Dsn(dsn);
        ILogger logger = options.getLogger();
        if (options.isDebug() && logger instanceof NoOpLogger) {
            options.setLogger(new SystemOutLogger());
            logger = options.getLogger();
        }
        logger.log(SentryLevel.INFO, "Initializing SDK with DSN: '%s'", options.getDsn());
        if (options.getOutboxPath() != null) {
            final File outboxDir = new File(options.getOutboxPath());
            outboxDir.mkdirs();
        }
        else {
            logger.log(SentryLevel.INFO, "No outbox dir path is defined in options.", new Object[0]);
        }
        if (options.getCacheDirPath() != null && !options.getCacheDirPath().isEmpty()) {
            final File cacheDir = new File(options.getCacheDirPath());
            cacheDir.mkdirs();
            options.setEnvelopeDiskCache(EnvelopeCache.create(options));
        }
        return true;
    }
    
    public static synchronized void close() {
        final IHub hub = getCurrentHub();
        Sentry.mainHub = NoOpHub.getInstance();
        hub.close();
    }
    
    @NotNull
    public static SentryId captureEvent(@NotNull final SentryEvent event) {
        return getCurrentHub().captureEvent(event);
    }
    
    @NotNull
    public static SentryId captureEvent(@NotNull final SentryEvent event, @Nullable final Object hint) {
        return getCurrentHub().captureEvent(event, hint);
    }
    
    @NotNull
    public static SentryId captureMessage(@NotNull final String message) {
        return getCurrentHub().captureMessage(message);
    }
    
    @NotNull
    public static SentryId captureMessage(@NotNull final String message, @NotNull final SentryLevel level) {
        return getCurrentHub().captureMessage(message, level);
    }
    
    @NotNull
    public static SentryId captureException(@NotNull final Throwable throwable) {
        return getCurrentHub().captureException(throwable);
    }
    
    @NotNull
    public static SentryId captureException(@NotNull final Throwable throwable, @Nullable final Object hint) {
        return getCurrentHub().captureException(throwable, hint);
    }
    
    public static void captureUserFeedback(@NotNull final UserFeedback userFeedback) {
        getCurrentHub().captureUserFeedback(userFeedback);
    }
    
    public static void addBreadcrumb(@NotNull final Breadcrumb breadcrumb, @Nullable final Object hint) {
        getCurrentHub().addBreadcrumb(breadcrumb, hint);
    }
    
    public static void addBreadcrumb(@NotNull final Breadcrumb breadcrumb) {
        getCurrentHub().addBreadcrumb(breadcrumb);
    }
    
    public static void addBreadcrumb(@NotNull final String message) {
        getCurrentHub().addBreadcrumb(message);
    }
    
    public static void addBreadcrumb(@NotNull final String message, @NotNull final String category) {
        getCurrentHub().addBreadcrumb(message, category);
    }
    
    public static void setLevel(@Nullable final SentryLevel level) {
        getCurrentHub().setLevel(level);
    }
    
    public static void setTransaction(@Nullable final String transaction) {
        getCurrentHub().setTransaction(transaction);
    }
    
    public static void setUser(@Nullable final User user) {
        getCurrentHub().setUser(user);
    }
    
    public static void setFingerprint(@NotNull final List<String> fingerprint) {
        getCurrentHub().setFingerprint(fingerprint);
    }
    
    public static void clearBreadcrumbs() {
        getCurrentHub().clearBreadcrumbs();
    }
    
    public static void setTag(@NotNull final String key, @NotNull final String value) {
        getCurrentHub().setTag(key, value);
    }
    
    public static void removeTag(@NotNull final String key) {
        getCurrentHub().removeTag(key);
    }
    
    public static void setExtra(@NotNull final String key, @NotNull final String value) {
        getCurrentHub().setExtra(key, value);
    }
    
    public static void removeExtra(@NotNull final String key) {
        getCurrentHub().removeExtra(key);
    }
    
    @NotNull
    public static SentryId getLastEventId() {
        return getCurrentHub().getLastEventId();
    }
    
    public static void pushScope() {
        if (!Sentry.globalHubMode) {
            getCurrentHub().pushScope();
        }
    }
    
    public static void popScope() {
        if (!Sentry.globalHubMode) {
            getCurrentHub().popScope();
        }
    }
    
    public static void withScope(@NotNull final ScopeCallback callback) {
        getCurrentHub().withScope(callback);
    }
    
    public static void configureScope(@NotNull final ScopeCallback callback) {
        getCurrentHub().configureScope(callback);
    }
    
    public static void bindClient(@NotNull final ISentryClient client) {
        getCurrentHub().bindClient(client);
    }
    
    public static void flush(final long timeoutMillis) {
        getCurrentHub().flush(timeoutMillis);
    }
    
    public static void startSession() {
        getCurrentHub().startSession();
    }
    
    public static void endSession() {
        getCurrentHub().endSession();
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final String name, @NotNull final String operation) {
        return getCurrentHub().startTransaction(name, operation);
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, final boolean bindToScope) {
        return getCurrentHub().startTransaction(name, operation, bindToScope);
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, @Nullable final String description) {
        return startTransaction(name, operation, description, false);
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, @Nullable final String description, final boolean bindToScope) {
        final ITransaction transaction = getCurrentHub().startTransaction(name, operation, bindToScope);
        transaction.setDescription(description);
        return transaction;
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final TransactionContext transactionContexts) {
        return getCurrentHub().startTransaction(transactionContexts);
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, final boolean bindToScope) {
        return getCurrentHub().startTransaction(transactionContexts, bindToScope);
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, @NotNull final CustomSamplingContext customSamplingContext) {
        return getCurrentHub().startTransaction(name, operation, customSamplingContext);
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, @NotNull final CustomSamplingContext customSamplingContext, final boolean bindToScope) {
        return getCurrentHub().startTransaction(name, operation, customSamplingContext, bindToScope);
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @NotNull final CustomSamplingContext customSamplingContext) {
        return getCurrentHub().startTransaction(transactionContexts, customSamplingContext);
    }
    
    @NotNull
    public static ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope) {
        return getCurrentHub().startTransaction(transactionContexts, customSamplingContext, bindToScope);
    }
    
    @ApiStatus.Internal
    @NotNull
    public static ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp) {
        return getCurrentHub().startTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp);
    }
    
    @ApiStatus.Internal
    @NotNull
    public static ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp, final boolean waitForChildren, @Nullable final TransactionFinishedCallback transactionFinishedCallback) {
        return getCurrentHub().startTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp, waitForChildren, transactionFinishedCallback);
    }
    
    @Nullable
    public static SentryTraceHeader traceHeaders() {
        return getCurrentHub().traceHeaders();
    }
    
    @Nullable
    public static ISpan getSpan() {
        return getCurrentHub().getSpan();
    }
    
    @Nullable
    public static Boolean isCrashedLastRun() {
        return getCurrentHub().isCrashedLastRun();
    }
    
    static {
        currentHub = new ThreadLocal<IHub>();
        Sentry.mainHub = NoOpHub.getInstance();
        Sentry.globalHubMode = false;
    }
    
    public interface OptionsConfiguration<T extends SentryOptions>
    {
        void configure(@NotNull final T p0);
    }
}
