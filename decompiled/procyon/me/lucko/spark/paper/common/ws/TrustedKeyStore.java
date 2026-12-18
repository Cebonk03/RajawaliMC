// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.ws;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Iterator;
import java.util.Base64;
import java.security.PrivateKey;
import java.util.HashSet;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;
import java.security.PublicKey;
import java.util.Set;
import java.security.KeyPair;
import java.util.concurrent.CompletableFuture;
import me.lucko.spark.paper.common.util.config.Configuration;

public class TrustedKeyStore
{
    private static final String TRUSTED_KEYS_OPTION = "trustedKeys";
    private final Configuration configuration;
    private final CompletableFuture<KeyPair> localKeyPair;
    private final Set<PublicKey> remoteTrustedKeys;
    private final Map<String, PublicKey> remotePendingKeys;
    
    public TrustedKeyStore(final Configuration configuration) {
        this.remotePendingKeys = new HashMap<String, PublicKey>();
        this.configuration = configuration;
        final CryptoAlgorithm crypto = ViewerSocketConnection.CRYPTO;
        Objects.requireNonNull(crypto);
        this.localKeyPair = CompletableFuture.supplyAsync(crypto::generateKeyPair);
        this.remoteTrustedKeys = new HashSet<PublicKey>();
        this.readTrustedKeys();
    }
    
    public PublicKey getLocalPublicKey() {
        return this.localKeyPair.join().getPublic();
    }
    
    public PrivateKey getLocalPrivateKey() {
        return this.localKeyPair.join().getPrivate();
    }
    
    public boolean isKeyTrusted(final PublicKey publicKey) {
        return publicKey != null && this.remoteTrustedKeys.contains(publicKey);
    }
    
    public void addPendingKey(final String clientId, final PublicKey publicKey) {
        this.remotePendingKeys.put(clientId, publicKey);
    }
    
    public boolean trustPendingKey(final String clientId) {
        final PublicKey key = this.remotePendingKeys.remove(clientId);
        if (key == null) {
            return false;
        }
        this.remoteTrustedKeys.add(key);
        this.writeTrustedKeys();
        return true;
    }
    
    private void readTrustedKeys() {
        for (final String encodedKey : this.configuration.getStringList("trustedKeys")) {
            try {
                final PublicKey publicKey = ViewerSocketConnection.CRYPTO.decodePublicKey(Base64.getDecoder().decode(encodedKey));
                this.remoteTrustedKeys.add(publicKey);
            }
            catch (final Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    private void writeTrustedKeys() {
        final List<String> encodedKeys = this.remoteTrustedKeys.stream().map(key -> Base64.getEncoder().encodeToString(key.getEncoded())).collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
        this.configuration.setStringList("trustedKeys", encodedKeys);
    }
}
