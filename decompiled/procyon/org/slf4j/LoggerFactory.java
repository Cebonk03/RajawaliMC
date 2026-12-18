// 
// Decompiled by Procyon v0.6.0
// 

package org.slf4j;

import org.slf4j.helpers.Util;
import java.util.Arrays;
import org.slf4j.event.LoggingEvent;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.Collection;
import org.slf4j.event.SubstituteLoggingEvent;
import org.slf4j.helpers.SubstituteLogger;
import java.util.Enumeration;
import java.io.IOException;
import java.util.LinkedHashSet;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.slf4j.spi.MDCAdapter;
import java.net.URL;
import java.util.Set;
import java.util.ServiceConfigurationError;
import org.slf4j.helpers.Reporter;
import java.security.PrivilegedAction;
import java.security.AccessController;
import java.util.Iterator;
import java.util.ServiceLoader;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.spi.SLF4JServiceProvider;
import org.slf4j.helpers.NOP_FallbackServiceProvider;
import org.slf4j.helpers.SubstituteServiceProvider;

public final class LoggerFactory
{
    static final String CODES_PREFIX = "https://www.slf4j.org/codes.html";
    static final String NO_PROVIDERS_URL = "https://www.slf4j.org/codes.html#noProviders";
    static final String IGNORED_BINDINGS_URL = "https://www.slf4j.org/codes.html#ignoredBindings";
    static final String MULTIPLE_BINDINGS_URL = "https://www.slf4j.org/codes.html#multiple_bindings";
    static final String VERSION_MISMATCH = "https://www.slf4j.org/codes.html#version_mismatch";
    static final String SUBSTITUTE_LOGGER_URL = "https://www.slf4j.org/codes.html#substituteLogger";
    static final String LOGGER_NAME_MISMATCH_URL = "https://www.slf4j.org/codes.html#loggerNameMismatch";
    static final String REPLAY_URL = "https://www.slf4j.org/codes.html#replay";
    static final String UNSUCCESSFUL_INIT_URL = "https://www.slf4j.org/codes.html#unsuccessfulInit";
    static final String UNSUCCESSFUL_INIT_MSG = "org.slf4j.LoggerFactory in failed state. Original exception was thrown EARLIER. See also https://www.slf4j.org/codes.html#unsuccessfulInit";
    static final String CONNECTED_WITH_MSG = "Connected with provider of type [";
    public static final String PROVIDER_PROPERTY_KEY = "slf4j.provider";
    static final int UNINITIALIZED = 0;
    static final int ONGOING_INITIALIZATION = 1;
    static final int FAILED_INITIALIZATION = 2;
    static final int SUCCESSFUL_INITIALIZATION = 3;
    static final int NOP_FALLBACK_INITIALIZATION = 4;
    static volatile int INITIALIZATION_STATE;
    static final SubstituteServiceProvider SUBST_PROVIDER;
    static final NOP_FallbackServiceProvider NOP_FALLBACK_SERVICE_PROVIDER;
    static final String DETECT_LOGGER_NAME_MISMATCH_PROPERTY = "slf4j.detectLoggerNameMismatch";
    static final String JAVA_VENDOR_PROPERTY = "java.vendor.url";
    static boolean DETECT_LOGGER_NAME_MISMATCH;
    static volatile SLF4JServiceProvider PROVIDER;
    private static final String[] API_COMPATIBILITY_LIST;
    private static final String STATIC_LOGGER_BINDER_PATH = "org/slf4j/impl/StaticLoggerBinder.class";
    
    static List<SLF4JServiceProvider> findServiceProviders() {
        final List<SLF4JServiceProvider> providerList = new ArrayList<SLF4JServiceProvider>();
        final ClassLoader classLoaderOfLoggerFactory = LoggerFactory.class.getClassLoader();
        final SLF4JServiceProvider explicitProvider = loadExplicitlySpecified(classLoaderOfLoggerFactory);
        if (explicitProvider != null) {
            providerList.add(explicitProvider);
            return providerList;
        }
        final ServiceLoader<SLF4JServiceProvider> serviceLoader = getServiceLoader(classLoaderOfLoggerFactory);
        final Iterator<SLF4JServiceProvider> iterator = serviceLoader.iterator();
        while (iterator.hasNext()) {
            safelyInstantiate(providerList, iterator);
        }
        return providerList;
    }
    
    private static ServiceLoader<SLF4JServiceProvider> getServiceLoader(final ClassLoader classLoaderOfLoggerFactory) {
        final SecurityManager securityManager = System.getSecurityManager();
        ServiceLoader<SLF4JServiceProvider> serviceLoader;
        if (securityManager == null) {
            serviceLoader = ServiceLoader.load(SLF4JServiceProvider.class, classLoaderOfLoggerFactory);
        }
        else {
            final PrivilegedAction<ServiceLoader<SLF4JServiceProvider>> action = () -> ServiceLoader.load(SLF4JServiceProvider.class, classLoaderOfLoggerFactory);
            serviceLoader = AccessController.doPrivileged(action);
        }
        return serviceLoader;
    }
    
    private static void safelyInstantiate(final List<SLF4JServiceProvider> providerList, final Iterator<SLF4JServiceProvider> iterator) {
        try {
            final SLF4JServiceProvider provider = iterator.next();
            providerList.add(provider);
        }
        catch (final ServiceConfigurationError e) {
            Reporter.error("A service provider failed to instantiate:\n" + e.getMessage());
        }
    }
    
    private LoggerFactory() {
    }
    
    static void reset() {
        LoggerFactory.INITIALIZATION_STATE = 0;
    }
    
    private static final void performInitialization() {
        bind();
        if (LoggerFactory.INITIALIZATION_STATE == 3) {
            versionSanityCheck();
        }
    }
    
    private static final void bind() {
        try {
            final List<SLF4JServiceProvider> providersList = findServiceProviders();
            reportMultipleBindingAmbiguity(providersList);
            if (providersList != null && !providersList.isEmpty()) {
                LoggerFactory.PROVIDER = providersList.get(0);
                earlyBindMDCAdapter();
                LoggerFactory.PROVIDER.initialize();
                LoggerFactory.INITIALIZATION_STATE = 3;
                reportActualBinding(providersList);
            }
            else {
                LoggerFactory.INITIALIZATION_STATE = 4;
                Reporter.warn("No SLF4J providers were found.");
                Reporter.warn("Defaulting to no-operation (NOP) logger implementation");
                Reporter.warn("See https://www.slf4j.org/codes.html#noProviders for further details.");
                final Set<URL> staticLoggerBinderPathSet = findPossibleStaticLoggerBinderPathSet();
                reportIgnoredStaticLoggerBinders(staticLoggerBinderPathSet);
            }
            postBindCleanUp();
        }
        catch (final Exception e) {
            failedBinding(e);
            throw new IllegalStateException("Unexpected initialization failure", e);
        }
    }
    
    private static void earlyBindMDCAdapter() {
        final MDCAdapter mdcAdapter = LoggerFactory.PROVIDER.getMDCAdapter();
        if (mdcAdapter != null) {
            MDC.setMDCAdapter(mdcAdapter);
        }
    }
    
    static SLF4JServiceProvider loadExplicitlySpecified(final ClassLoader classLoader) {
        final String explicitlySpecified = System.getProperty("slf4j.provider");
        if (null == explicitlySpecified || explicitlySpecified.isEmpty()) {
            return null;
        }
        try {
            final String message = String.format("Attempting to load provider \"%s\" specified via \"%s\" system property", explicitlySpecified, "slf4j.provider");
            Reporter.info(message);
            final Class<?> clazz = classLoader.loadClass(explicitlySpecified);
            final Constructor<?> constructor = clazz.getConstructor((Class<?>[])new Class[0]);
            final Object provider = constructor.newInstance(new Object[0]);
            return (SLF4JServiceProvider)provider;
        }
        catch (final ClassNotFoundException | NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            final String message2 = String.format("Failed to instantiate the specified SLF4JServiceProvider (%s)", explicitlySpecified);
            Reporter.error(message2, e);
            return null;
        }
        catch (final ClassCastException e2) {
            final String message2 = String.format("Specified SLF4JServiceProvider (%s) does not implement SLF4JServiceProvider interface", explicitlySpecified);
            Reporter.error(message2, e2);
            return null;
        }
    }
    
    private static void reportIgnoredStaticLoggerBinders(final Set<URL> staticLoggerBinderPathSet) {
        if (staticLoggerBinderPathSet.isEmpty()) {
            return;
        }
        Reporter.warn("Class path contains SLF4J bindings targeting slf4j-api versions 1.7.x or earlier.");
        for (final URL path : staticLoggerBinderPathSet) {
            Reporter.warn("Ignoring binding found at [" + path + "]");
        }
        Reporter.warn("See https://www.slf4j.org/codes.html#ignoredBindings for an explanation.");
    }
    
    static Set<URL> findPossibleStaticLoggerBinderPathSet() {
        final Set<URL> staticLoggerBinderPathSet = new LinkedHashSet<URL>();
        try {
            final ClassLoader loggerFactoryClassLoader = LoggerFactory.class.getClassLoader();
            Enumeration<URL> paths;
            if (loggerFactoryClassLoader == null) {
                paths = ClassLoader.getSystemResources("org/slf4j/impl/StaticLoggerBinder.class");
            }
            else {
                paths = loggerFactoryClassLoader.getResources("org/slf4j/impl/StaticLoggerBinder.class");
            }
            while (paths.hasMoreElements()) {
                final URL path = paths.nextElement();
                staticLoggerBinderPathSet.add(path);
            }
        }
        catch (final IOException ioe) {
            Reporter.error("Error getting resources from path", ioe);
        }
        return staticLoggerBinderPathSet;
    }
    
    private static void postBindCleanUp() {
        fixSubstituteLoggers();
        replayEvents();
        LoggerFactory.SUBST_PROVIDER.getSubstituteLoggerFactory().clear();
    }
    
    private static void fixSubstituteLoggers() {
        synchronized (LoggerFactory.SUBST_PROVIDER) {
            LoggerFactory.SUBST_PROVIDER.getSubstituteLoggerFactory().postInitialization();
            for (final SubstituteLogger substLogger : LoggerFactory.SUBST_PROVIDER.getSubstituteLoggerFactory().getLoggers()) {
                final Logger logger = getLogger(substLogger.getName());
                substLogger.setDelegate(logger);
            }
        }
    }
    
    static void failedBinding(final Throwable t) {
        LoggerFactory.INITIALIZATION_STATE = 2;
        Reporter.error("Failed to instantiate SLF4J LoggerFactory", t);
    }
    
    private static void replayEvents() {
        final LinkedBlockingQueue<SubstituteLoggingEvent> queue = LoggerFactory.SUBST_PROVIDER.getSubstituteLoggerFactory().getEventQueue();
        final int queueSize = queue.size();
        int count = 0;
        final int maxDrain = 128;
        final List<SubstituteLoggingEvent> eventList = new ArrayList<SubstituteLoggingEvent>(128);
        while (true) {
            final int numDrained = queue.drainTo(eventList, 128);
            if (numDrained == 0) {
                break;
            }
            for (final SubstituteLoggingEvent event : eventList) {
                replaySingleEvent(event);
                if (count++ == 0) {
                    emitReplayOrSubstituionWarning(event, queueSize);
                }
            }
            eventList.clear();
        }
    }
    
    private static void emitReplayOrSubstituionWarning(final SubstituteLoggingEvent event, final int queueSize) {
        if (event.getLogger().isDelegateEventAware()) {
            emitReplayWarning(queueSize);
        }
        else if (!event.getLogger().isDelegateNOP()) {
            emitSubstitutionWarning();
        }
    }
    
    private static void replaySingleEvent(final SubstituteLoggingEvent event) {
        if (event == null) {
            return;
        }
        final SubstituteLogger substLogger = event.getLogger();
        final String loggerName = substLogger.getName();
        if (substLogger.isDelegateNull()) {
            throw new IllegalStateException("Delegate logger cannot be null at this state.");
        }
        if (!substLogger.isDelegateNOP()) {
            if (substLogger.isDelegateEventAware()) {
                if (substLogger.isEnabledForLevel(event.getLevel())) {
                    substLogger.log((LoggingEvent)event);
                }
            }
            else {
                Reporter.warn(loggerName);
            }
        }
    }
    
    private static void emitSubstitutionWarning() {
        Reporter.warn("The following set of substitute loggers may have been accessed");
        Reporter.warn("during the initialization phase. Logging calls during this");
        Reporter.warn("phase were not honored. However, subsequent logging calls to these");
        Reporter.warn("loggers will work as normally expected.");
        Reporter.warn("See also https://www.slf4j.org/codes.html#substituteLogger");
    }
    
    private static void emitReplayWarning(final int eventCount) {
        Reporter.warn("A number (" + eventCount + ") of logging calls during the initialization phase have been intercepted and are");
        Reporter.warn("now being replayed. These are subject to the filtering rules of the underlying logging system.");
        Reporter.warn("See also https://www.slf4j.org/codes.html#replay");
    }
    
    private static final void versionSanityCheck() {
        try {
            final String requested = LoggerFactory.PROVIDER.getRequestedApiVersion();
            boolean match = false;
            for (final String aAPI_COMPATIBILITY_LIST : LoggerFactory.API_COMPATIBILITY_LIST) {
                if (requested.startsWith(aAPI_COMPATIBILITY_LIST)) {
                    match = true;
                }
            }
            if (!match) {
                Reporter.warn("The requested version " + requested + " by your slf4j provider is not compatible with " + Arrays.asList(LoggerFactory.API_COMPATIBILITY_LIST).toString());
                Reporter.warn("See https://www.slf4j.org/codes.html#version_mismatch for further details.");
            }
        }
        catch (final Throwable e) {
            Reporter.error("Unexpected problem occurred during version sanity check", e);
        }
    }
    
    private static boolean isAmbiguousProviderList(final List<SLF4JServiceProvider> providerList) {
        return providerList.size() > 1;
    }
    
    private static void reportMultipleBindingAmbiguity(final List<SLF4JServiceProvider> providerList) {
        if (isAmbiguousProviderList(providerList)) {
            Reporter.warn("Class path contains multiple SLF4J providers.");
            for (final SLF4JServiceProvider provider : providerList) {
                Reporter.warn("Found provider [" + provider + "]");
            }
            Reporter.warn("See https://www.slf4j.org/codes.html#multiple_bindings for an explanation.");
        }
    }
    
    private static void reportActualBinding(final List<SLF4JServiceProvider> providerList) {
        if (providerList.isEmpty()) {
            throw new IllegalStateException("No providers were found which is impossible after successful initialization.");
        }
        if (isAmbiguousProviderList(providerList)) {
            Reporter.info("Actual provider is of type [" + providerList.get(0) + "]");
        }
        else {
            final SLF4JServiceProvider provider = providerList.get(0);
            Reporter.debug("Connected with provider of type [" + provider.getClass().getName() + "]");
        }
    }
    
    public static Logger getLogger(final String name) {
        final ILoggerFactory iLoggerFactory = getILoggerFactory();
        return iLoggerFactory.getLogger(name);
    }
    
    public static Logger getLogger(final Class<?> clazz) {
        final Logger logger = getLogger(clazz.getName());
        if (LoggerFactory.DETECT_LOGGER_NAME_MISMATCH) {
            final Class<?> autoComputedCallingClass = Util.getCallingClass();
            if (autoComputedCallingClass != null && nonMatchingClasses(clazz, autoComputedCallingClass)) {
                Reporter.warn(String.format("Detected logger name mismatch. Given name: \"%s\"; computed name: \"%s\".", logger.getName(), autoComputedCallingClass.getName()));
                Reporter.warn("See https://www.slf4j.org/codes.html#loggerNameMismatch for an explanation");
            }
        }
        return logger;
    }
    
    private static boolean nonMatchingClasses(final Class<?> clazz, final Class<?> autoComputedCallingClass) {
        return !autoComputedCallingClass.isAssignableFrom(clazz);
    }
    
    public static ILoggerFactory getILoggerFactory() {
        return getProvider().getLoggerFactory();
    }
    
    static SLF4JServiceProvider getProvider() {
        if (LoggerFactory.INITIALIZATION_STATE == 0) {
            synchronized (LoggerFactory.class) {
                if (LoggerFactory.INITIALIZATION_STATE == 0) {
                    LoggerFactory.INITIALIZATION_STATE = 1;
                    performInitialization();
                }
            }
        }
        switch (LoggerFactory.INITIALIZATION_STATE) {
            case 3: {
                return LoggerFactory.PROVIDER;
            }
            case 4: {
                return LoggerFactory.NOP_FALLBACK_SERVICE_PROVIDER;
            }
            case 2: {
                throw new IllegalStateException("org.slf4j.LoggerFactory in failed state. Original exception was thrown EARLIER. See also https://www.slf4j.org/codes.html#unsuccessfulInit");
            }
            case 1: {
                return LoggerFactory.SUBST_PROVIDER;
            }
            default: {
                throw new IllegalStateException("Unreachable code");
            }
        }
    }
    
    static {
        LoggerFactory.INITIALIZATION_STATE = 0;
        SUBST_PROVIDER = new SubstituteServiceProvider();
        NOP_FALLBACK_SERVICE_PROVIDER = new NOP_FallbackServiceProvider();
        LoggerFactory.DETECT_LOGGER_NAME_MISMATCH = Util.safeGetBooleanSystemProperty("slf4j.detectLoggerNameMismatch");
        API_COMPATIBILITY_LIST = new String[] { "2.0" };
    }
}
