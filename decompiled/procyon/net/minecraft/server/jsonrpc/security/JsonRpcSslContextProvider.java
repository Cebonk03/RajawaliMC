// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.security;

import com.mojang.logging.LogUtils;
import java.io.InputStream;
import io.netty.handler.ssl.SslContextBuilder;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.KeyManagerFactory;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.io.File;
import io.netty.handler.ssl.SslContext;
import org.slf4j.Logger;

public class JsonRpcSslContextProvider
{
    private static final String PASSWORD_ENV_VARIABLE_KEY = "MINECRAFT_MANAGEMENT_TLS_KEYSTORE_PASSWORD";
    private static final String PASSWORD_SYSTEM_PROPERTY_KEY = "management.tls.keystore.password";
    private static final Logger log;
    
    public static SslContext createFrom(final String keystore, final String password) throws Exception {
        if (keystore.isEmpty()) {
            throw new IllegalArgumentException("TLS is enabled but keystore is not configured");
        }
        final File file = new File(keystore);
        if (file.exists() && file.isFile()) {
            final String keystorePassword = getKeystorePassword(password);
            return loadKeystoreFromPath(file, keystorePassword);
        }
        throw new IllegalArgumentException("Supplied keystore is not a file or does not exist: '" + keystore);
    }
    
    private static String getKeystorePassword(final String password) {
        final String string = System.getenv().get("MINECRAFT_MANAGEMENT_TLS_KEYSTORE_PASSWORD");
        if (string != null) {
            return string;
        }
        final String property = System.getProperty("management.tls.keystore.password", null);
        return (property != null) ? property : password;
    }
    
    private static SslContext loadKeystoreFromPath(final File path, final String password) throws Exception {
        final KeyStore instance = KeyStore.getInstance("PKCS12");
        try (final InputStream inputStream = new FileInputStream(path)) {
            instance.load(inputStream, password.toCharArray());
        }
        final KeyManagerFactory instance2 = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        instance2.init(instance, password.toCharArray());
        final TrustManagerFactory instance3 = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        instance3.init(instance);
        return SslContextBuilder.forServer(instance2).trustManager(instance3).build();
    }
    
    public static void printInstructions() {
        JsonRpcSslContextProvider.log.info("To use TLS for the management server, please follow these steps:");
        JsonRpcSslContextProvider.log.info("1. Set the server property 'management-server-tls-enabled' to 'true' to enable TLS");
        JsonRpcSslContextProvider.log.info("2. Create a keystore file of type PKCS12 containing your server certificate and private key");
        JsonRpcSslContextProvider.log.info("3. Set the server property 'management-server-tls-keystore' to the path of your keystore file");
        JsonRpcSslContextProvider.log.info("4. Set the keystore password via the environment variable 'MINECRAFT_MANAGEMENT_TLS_KEYSTORE_PASSWORD', or system property 'management.tls.keystore.password', or server property 'management-server-tls-keystore-password'");
        JsonRpcSslContextProvider.log.info("5. Restart the server to apply the changes.");
    }
    
    static {
        log = LogUtils.getLogger();
    }
}
