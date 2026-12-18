// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.net.ssl;

import java.util.Objects;
import org.apache.logging.log4j.core.config.ConfigurationSource;
import org.apache.logging.log4j.core.util.NetUtils;
import java.util.Arrays;
import java.io.FileNotFoundException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.io.InputStream;
import java.io.IOException;
import java.security.KeyStore;

public class AbstractKeyStoreConfiguration extends StoreConfiguration<KeyStore>
{
    private final String keyStoreType;
    private final transient KeyStore keyStore;
    
    public AbstractKeyStoreConfiguration(final String location, final PasswordProvider passwordProvider, final String keyStoreType) throws StoreConfigurationException {
        super(location, passwordProvider);
        this.keyStoreType = ((keyStoreType == null) ? SslConfigurationDefaults.KEYSTORE_TYPE : keyStoreType);
        this.keyStore = this.load();
    }
    
    @Deprecated
    public AbstractKeyStoreConfiguration(final String location, final char[] password, final String keyStoreType) throws StoreConfigurationException {
        this(location, (PasswordProvider)new MemoryPasswordProvider(password), keyStoreType);
    }
    
    @Deprecated
    public AbstractKeyStoreConfiguration(final String location, final String password, final String keyStoreType) throws StoreConfigurationException {
        this(location, (PasswordProvider)new MemoryPasswordProvider((char[])((password == null) ? null : password.toCharArray())), keyStoreType);
    }
    
    @Override
    protected KeyStore load() throws StoreConfigurationException {
        final String loadLocation = this.getLocation();
        final char[] password = this.getPasswordAsCharArray();
        AbstractKeyStoreConfiguration.LOGGER.debug("Loading keystore from location {}", loadLocation);
        try {
            final KeyStore ks = KeyStore.getInstance(this.keyStoreType);
            if (loadLocation == null) {
                if (this.keyStoreType.equalsIgnoreCase("JKS") || this.keyStoreType.equalsIgnoreCase("PKCS12")) {
                    throw new IOException("The location is null");
                }
                ks.load(null, password);
                AbstractKeyStoreConfiguration.LOGGER.debug("KeyStore successfully loaded");
                return ks;
            }
            else {
                try (final InputStream fin = openInputStream(loadLocation)) {
                    ks.load(fin, password);
                    AbstractKeyStoreConfiguration.LOGGER.debug("KeyStore successfully loaded from location {}", loadLocation);
                    return ks;
                }
            }
        }
        catch (final CertificateException e) {
            AbstractKeyStoreConfiguration.LOGGER.error("No Provider supports a KeyStoreSpi implementation for the specified type {} for location {}", this.keyStoreType, loadLocation, e);
            throw new StoreConfigurationException(loadLocation, (Exception)e);
        }
        catch (final NoSuchAlgorithmException e2) {
            AbstractKeyStoreConfiguration.LOGGER.error("The algorithm used to check the integrity of the keystore cannot be found for location {}", loadLocation, e2);
            throw new StoreConfigurationException(loadLocation, (Exception)e2);
        }
        catch (final KeyStoreException e3) {
            AbstractKeyStoreConfiguration.LOGGER.error("KeyStoreException for location {}", loadLocation, e3);
            throw new StoreConfigurationException(loadLocation, (Exception)e3);
        }
        catch (final FileNotFoundException e4) {
            AbstractKeyStoreConfiguration.LOGGER.error("The keystore file {} is not found", loadLocation, e4);
            throw new StoreConfigurationException(loadLocation, (Exception)e4);
        }
        catch (final IOException e5) {
            AbstractKeyStoreConfiguration.LOGGER.error("Something is wrong with the format of the keystore or the given password for location {}", loadLocation, e5);
            throw new StoreConfigurationException(loadLocation, (Exception)e5);
        }
        finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }
    
    private static InputStream openInputStream(final String filePathOrUri) {
        return ConfigurationSource.fromUri(NetUtils.toURI(filePathOrUri)).getInputStream();
    }
    
    public KeyStore getKeyStore() {
        return this.keyStore;
    }
    
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = 31 * result + ((this.keyStoreType == null) ? 0 : this.keyStoreType.hashCode());
        return result;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!super.equals(obj)) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final AbstractKeyStoreConfiguration other = (AbstractKeyStoreConfiguration)obj;
        return Objects.equals(this.keyStoreType, other.keyStoreType);
    }
    
    public String getKeyStoreType() {
        return this.keyStoreType;
    }
}
