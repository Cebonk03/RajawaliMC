// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.net.ssl;

import java.util.Objects;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.jspecify.annotations.NullUnmarked;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import javax.net.ssl.TrustManager;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLContext;
import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.jspecify.annotations.NullMarked;

@NullMarked
@Plugin(name = "Ssl", category = "Core", printObject = true)
public class SslConfiguration
{
    private static final StatusLogger LOGGER;
    private final String protocol;
    private final boolean verifyHostName;
    private final KeyStoreConfiguration keyStoreConfig;
    private final TrustStoreConfiguration trustStoreConfig;
    private final transient SSLContext sslContext;
    
    private SslConfiguration(final String protocol, final boolean verifyHostName, final KeyStoreConfiguration keyStoreConfig, final TrustStoreConfiguration trustStoreConfig) {
        this.keyStoreConfig = keyStoreConfig;
        this.trustStoreConfig = trustStoreConfig;
        final String effectiveProtocol = (protocol == null) ? "TLS" : protocol;
        this.protocol = effectiveProtocol;
        this.verifyHostName = verifyHostName;
        this.sslContext = createSslContext(effectiveProtocol, keyStoreConfig, trustStoreConfig);
    }
    
    public void clearSecrets() {
        if (this.keyStoreConfig != null) {
            this.keyStoreConfig.clearSecrets();
        }
        if (this.trustStoreConfig != null) {
            this.trustStoreConfig.clearSecrets();
        }
    }
    
    @Deprecated
    public SSLSocketFactory getSslSocketFactory() {
        return this.sslContext.getSocketFactory();
    }
    
    @Deprecated
    public SSLServerSocketFactory getSslServerSocketFactory() {
        return this.sslContext.getServerSocketFactory();
    }
    
    private static SSLContext createDefaultSslContext(final String protocol) {
        try {
            return SSLContext.getDefault();
        }
        catch (final NoSuchAlgorithmException defaultContextError) {
            SslConfiguration.LOGGER.error("Failed to create an `SSLContext` using the default configuration, falling back to creating an empty one", defaultContextError);
            try {
                final SSLContext emptyContext = SSLContext.getInstance(protocol);
                emptyContext.init(new KeyManager[0], new TrustManager[0], null);
                return emptyContext;
            }
            catch (final Exception emptyContextError) {
                SslConfiguration.LOGGER.error("Failed to create an empty `SSLContext`", emptyContextError);
                return null;
            }
        }
    }
    
    private static SSLContext createSslContext(final String protocol, final KeyStoreConfiguration keyStoreConfig, final TrustStoreConfiguration trustStoreConfig) {
        try {
            final SSLContext sslContext = SSLContext.getInstance(protocol);
            final KeyManager[] keyManagers = loadKeyManagers(keyStoreConfig);
            final TrustManager[] trustManagers = loadTrustManagers(trustStoreConfig);
            sslContext.init(keyManagers, trustManagers, null);
            return sslContext;
        }
        catch (final Exception error) {
            SslConfiguration.LOGGER.error("Failed to create an `SSLContext` using the provided configuration, falling back to a default instance", error);
            return createDefaultSslContext(protocol);
        }
    }
    
    private static KeyManager[] loadKeyManagers(final KeyStoreConfiguration config) throws Exception {
        if (config == null) {
            return new KeyManager[0];
        }
        final KeyManagerFactory factory = KeyManagerFactory.getInstance(config.getKeyManagerFactoryAlgorithm());
        final char[] password = config.getPasswordAsCharArray();
        try {
            factory.init(config.getKeyStore(), password);
        }
        finally {
            config.clearSecrets();
        }
        return factory.getKeyManagers();
    }
    
    private static TrustManager[] loadTrustManagers(final TrustStoreConfiguration config) throws Exception {
        if (config == null) {
            return new TrustManager[0];
        }
        final TrustManagerFactory factory = TrustManagerFactory.getInstance(config.getTrustManagerFactoryAlgorithm());
        factory.init(config.getKeyStore());
        return factory.getTrustManagers();
    }
    
    @NullUnmarked
    @PluginFactory
    public static SslConfiguration createSSLConfiguration(@PluginAttribute("protocol") final String protocol, @PluginElement("KeyStore") final KeyStoreConfiguration keyStoreConfig, @PluginElement("TrustStore") final TrustStoreConfiguration trustStoreConfig) {
        return new SslConfiguration(protocol, false, keyStoreConfig, trustStoreConfig);
    }
    
    @NullUnmarked
    public static SslConfiguration createSSLConfiguration(@PluginAttribute("protocol") final String protocol, @PluginElement("KeyStore") final KeyStoreConfiguration keyStoreConfig, @PluginElement("TrustStore") final TrustStoreConfiguration trustStoreConfig, @PluginAttribute("verifyHostName") final boolean verifyHostName) {
        return new SslConfiguration(protocol, verifyHostName, keyStoreConfig, trustStoreConfig);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.keyStoreConfig, this.protocol, this.sslContext, this.trustStoreConfig);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final SslConfiguration other = (SslConfiguration)obj;
        return Objects.equals(this.protocol, other.protocol) && Objects.equals(this.verifyHostName, other.verifyHostName) && Objects.equals(this.keyStoreConfig, other.keyStoreConfig) && Objects.equals(this.trustStoreConfig, other.trustStoreConfig);
    }
    
    public String getProtocol() {
        return this.protocol;
    }
    
    public boolean isVerifyHostName() {
        return this.verifyHostName;
    }
    
    public KeyStoreConfiguration getKeyStoreConfig() {
        return this.keyStoreConfig;
    }
    
    public TrustStoreConfiguration getTrustStoreConfig() {
        return this.trustStoreConfig;
    }
    
    public SSLContext getSslContext() {
        return this.sslContext;
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
