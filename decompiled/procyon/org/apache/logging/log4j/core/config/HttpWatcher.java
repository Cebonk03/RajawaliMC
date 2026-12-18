// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config;

import java.net.URISyntaxException;
import java.io.IOException;
import java.time.Instant;
import org.apache.logging.log4j.util.Strings;
import org.apache.logging.log4j.util.Supplier;
import java.util.Objects;
import java.io.InputStream;
import org.apache.logging.log4j.core.util.internal.HttpInputStreamUtil;
import org.apache.logging.log4j.core.util.internal.LastModifiedSource;
import org.apache.logging.log4j.core.util.Watcher;
import java.net.MalformedURLException;
import org.apache.logging.log4j.util.PropertiesUtil;
import org.apache.logging.log4j.core.util.Source;
import org.apache.logging.log4j.status.StatusLogger;
import java.util.List;
import java.net.URL;
import org.apache.logging.log4j.core.util.AuthorizationProvider;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.plugins.PluginAliases;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.util.AbstractWatcher;

@Plugin(name = "http", category = "Watcher", elementType = "watcher", printObject = true)
@PluginAliases({ "https" })
public class HttpWatcher extends AbstractWatcher
{
    private final Logger LOGGER;
    private AuthorizationProvider authorizationProvider;
    private URL url;
    private volatile long lastModifiedMillis;
    private static final String HTTP = "http";
    private static final String HTTPS = "https";
    
    public HttpWatcher(final Configuration configuration, final Reconfigurable reconfigurable, final List<ConfigurationListener> configurationListeners, final long lastModifiedMillis) {
        super(configuration, reconfigurable, configurationListeners);
        this.LOGGER = StatusLogger.getLogger();
        this.lastModifiedMillis = lastModifiedMillis;
    }
    
    @Override
    public long getLastModified() {
        return this.lastModifiedMillis;
    }
    
    @Override
    public boolean isModified() {
        return this.refreshConfiguration();
    }
    
    @Override
    public void watching(final Source source) {
        if (!source.getURI().getScheme().equals("http") && !source.getURI().getScheme().equals("https")) {
            throw new IllegalArgumentException("HttpWatcher requires a url using the HTTP or HTTPS protocol, not " + source.getURI().getScheme());
        }
        try {
            this.url = source.getURI().toURL();
            this.authorizationProvider = ConfigurationFactory.authorizationProvider(PropertiesUtil.getProperties());
        }
        catch (final MalformedURLException ex) {
            throw new IllegalArgumentException("Invalid URL for HttpWatcher " + source.getURI(), ex);
        }
        super.watching(source);
    }
    
    @Override
    public Watcher newWatcher(final Reconfigurable reconfigurable, final List<ConfigurationListener> listeners, final long lastModifiedMillis) {
        final HttpWatcher watcher = new HttpWatcher(this.getConfiguration(), reconfigurable, listeners, lastModifiedMillis);
        if (this.getSource() != null) {
            watcher.watching(this.getSource());
        }
        return watcher;
    }
    
    private boolean refreshConfiguration() {
        try {
            final LastModifiedSource source = new LastModifiedSource(this.url.toURI(), this.lastModifiedMillis);
            final HttpInputStreamUtil.Result result = HttpInputStreamUtil.getInputStream(source, this.authorizationProvider);
            this.lastModifiedMillis = source.getLastModified();
            switch (HttpWatcher.HttpWatcher$1.$SwitchMap$org$apache$logging$log4j$core$util$internal$Status[result.getStatus().ordinal()]) {
                case 1: {
                    return false;
                }
                case 2: {
                    final ConfigurationSource configSource = this.getConfiguration().getConfigurationSource();
                    try {
                        configSource.setData(HttpInputStreamUtil.readStream((InputStream)Objects.requireNonNull(result.getInputStream())));
                        configSource.setModifiedMillis(source.getLastModified());
                        this.LOGGER.info("{} resource at {} was modified on {}", (Supplier<?>[])new Supplier[] { () -> Strings.toRootUpperCase(this.url.getProtocol()), () -> this.url.toExternalForm(), () -> Instant.ofEpochMilli(source.getLastModified()) });
                        return true;
                    }
                    catch (final IOException e) {
                        this.LOGGER.error("Error accessing configuration at {}", this.url.toExternalForm(), e);
                        return false;
                    }
                }
                case 3: {
                    this.LOGGER.warn("{} resource at {} was not found", (Supplier<?>[])new Supplier[] { () -> Strings.toRootUpperCase(this.url.getProtocol()), () -> this.url.toExternalForm() });
                    return false;
                }
                default: {
                    this.LOGGER.warn("Unexpected error retrieving {} resource at {}", (Supplier<?>[])new Supplier[] { () -> Strings.toRootUpperCase(this.url.getProtocol()), () -> this.url.toExternalForm() });
                    return false;
                }
            }
        }
        catch (final URISyntaxException ex) {
            this.LOGGER.error("Bad configuration file URL {}", this.url.toExternalForm(), ex);
            return false;
        }
    }
}
