// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import org.apache.logging.log4j.status.StatusLogger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.HashSet;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Comparator;
import org.apache.logging.log4j.spi.LoggerContextFactory;
import org.apache.logging.log4j.simple.internal.SimpleProvider;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.ServiceLoader;
import java.util.Enumeration;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Properties;
import java.io.IOException;
import java.net.URL;
import org.apache.logging.log4j.Logger;
import java.util.concurrent.locks.Lock;
import java.util.Collection;
import org.apache.logging.log4j.spi.Provider;
import aQute.bnd.annotation.spi.ServiceConsumer;

@InternalApi
@ServiceConsumer(value = Provider.class, resolution = "optional", cardinality = "multiple")
public final class ProviderUtil
{
    static final String PROVIDER_RESOURCE = "META-INF/log4j-provider.properties";
    static final Collection<Provider> PROVIDERS;
    static final Lock STARTUP_LOCK;
    private static final String[] COMPATIBLE_API_VERSIONS;
    private static final Logger LOGGER;
    private static volatile Provider PROVIDER;
    
    private ProviderUtil() {
    }
    
    static void addProvider(final Provider provider) {
        if (validVersion(provider.getVersions())) {
            ProviderUtil.PROVIDERS.add(provider);
            ProviderUtil.LOGGER.debug("Loaded provider:\n{}", provider);
        }
        else {
            ProviderUtil.LOGGER.warn("Ignoring provider for incompatible version {}:\n{}", provider.getVersions(), provider);
        }
    }
    
    @SuppressFBWarnings(value = { "URLCONNECTION_SSRF_FD" }, justification = "Uses a fixed URL that ends in 'META-INF/log4j-provider.properties'.")
    static void loadProvider(final URL url, final ClassLoader cl) {
        try {
            final Properties props = PropertiesUtil.loadClose(url.openStream(), url);
            addProvider(new Provider(props, url, cl));
        }
        catch (final IOException e) {
            ProviderUtil.LOGGER.error("Unable to open {}", url, e);
        }
    }
    
    @Deprecated
    static void loadProviders(final Enumeration<URL> urls, final ClassLoader cl) {
        if (urls != null) {
            while (urls.hasMoreElements()) {
                loadProvider(urls.nextElement(), cl);
            }
        }
    }
    
    public static Provider getProvider() {
        lazyInit();
        return ProviderUtil.PROVIDER;
    }
    
    public static Iterable<Provider> getProviders() {
        lazyInit();
        return ProviderUtil.PROVIDERS;
    }
    
    public static boolean hasProviders() {
        lazyInit();
        return !ProviderUtil.PROVIDERS.isEmpty();
    }
    
    static void lazyInit() {
        if (ProviderUtil.PROVIDER == null) {
            try {
                ProviderUtil.STARTUP_LOCK.lockInterruptibly();
                try {
                    if (ProviderUtil.PROVIDER == null) {
                        ServiceLoaderUtil.safeStream(Provider.class, (ServiceLoader<? extends Provider>)ServiceLoader.load((Class<? extends S>)Provider.class, ProviderUtil.class.getClassLoader()), ProviderUtil.LOGGER).filter(provider -> validVersion(provider.getVersions())).forEach(ProviderUtil::addProvider);
                        for (final LoaderUtil.UrlResource resource : LoaderUtil.findUrlResources("META-INF/log4j-provider.properties", false)) {
                            loadProvider(resource.getUrl(), resource.getClassLoader());
                        }
                        ProviderUtil.PROVIDER = selectProvider(PropertiesUtil.getProperties(), ProviderUtil.PROVIDERS, ProviderUtil.LOGGER);
                    }
                }
                finally {
                    ProviderUtil.STARTUP_LOCK.unlock();
                }
            }
            catch (final InterruptedException e) {
                ProviderUtil.LOGGER.fatal("Interrupted before Log4j Providers could be loaded.", e);
                Thread.currentThread().interrupt();
            }
        }
    }
    
    static Provider selectProvider(final PropertiesUtil properties, final Collection<Provider> providers, final Logger statusLogger) {
        Provider selected = null;
        final String providerClass = properties.getStringProperty("log4j.provider");
        if (providerClass != null) {
            if (SimpleProvider.class.getName().equals(providerClass)) {
                selected = new SimpleProvider();
            }
            else {
                try {
                    selected = LoaderUtil.newInstanceOf(providerClass);
                }
                catch (final Exception e) {
                    statusLogger.error("Unable to create provider {}.\nFalling back to default selection process.", ProviderUtil.PROVIDER, e);
                }
            }
        }
        final String factoryClassName = properties.getStringProperty("log4j2.loggerContextFactory");
        if (factoryClassName != null) {
            if (selected != null) {
                statusLogger.warn("Ignoring {} system property, since {} was set.", "log4j2.loggerContextFactory", "log4j.provider");
            }
            else {
                statusLogger.warn("Usage of the {} property is deprecated. Use the {} property instead.", "log4j2.loggerContextFactory", "log4j.provider");
                for (final Provider provider : providers) {
                    if (factoryClassName.equals(provider.getClassName())) {
                        selected = provider;
                        break;
                    }
                }
            }
            if (selected == null) {
                statusLogger.warn("No provider found using {} as logger context factory. The factory will be instantiated directly.", factoryClassName);
                try {
                    final Class<?> clazz = LoaderUtil.loadClass(factoryClassName);
                    if (LoggerContextFactory.class.isAssignableFrom(clazz)) {
                        selected = new Provider(null, "", clazz.asSubclass(LoggerContextFactory.class));
                    }
                    else {
                        statusLogger.error("Class {} specified in the {} system property does not extend {}", factoryClassName, "log4j2.loggerContextFactory", LoggerContextFactory.class.getName());
                    }
                }
                catch (final Exception e2) {
                    statusLogger.error("Unable to create class {} specified in the {} system property", factoryClassName, "log4j2.loggerContextFactory", e2);
                }
            }
        }
        if (selected == null) {
            final Comparator<Provider> comparator = Comparator.comparing((Function<? super Provider, ? extends Comparable>)Provider::getPriority);
            switch (providers.size()) {
                case 0: {
                    statusLogger.error("Log4j API could not find a logging provider.");
                    break;
                }
                case 1: {
                    break;
                }
                default: {
                    statusLogger.warn(providers.stream().sorted(comparator).map((Function<? super Provider, ?>)Provider::toString).collect((Collector<? super Object, ?, String>)Collectors.joining("\n", "Log4j API found multiple logging providers:\n", "")));
                    break;
                }
            }
            selected = providers.stream().max(comparator).orElseGet(SimpleProvider::new);
        }
        statusLogger.info("Using provider:\n{}", selected);
        return selected;
    }
    
    public static ClassLoader findClassLoader() {
        return LoaderUtil.getThreadContextClassLoader();
    }
    
    private static boolean validVersion(final String version) {
        for (final String v : ProviderUtil.COMPATIBLE_API_VERSIONS) {
            if (version.startsWith(v)) {
                return true;
            }
        }
        return false;
    }
    
    static {
        PROVIDERS = new HashSet<Provider>();
        STARTUP_LOCK = new ReentrantLock();
        COMPATIBLE_API_VERSIONS = new String[] { "2.6.0" };
        LOGGER = StatusLogger.getLogger();
    }
}
