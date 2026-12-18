// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.yggdrasil;

import java.nio.ByteBuffer;
import com.google.gson.annotations.SerializedName;
import java.util.concurrent.Executors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.slf4j.LoggerFactory;
import java.security.SignatureException;
import java.util.Base64;
import com.mojang.authlib.properties.Property;
import java.security.InvalidKeyException;
import java.security.Signature;
import java.util.Collection;
import com.mojang.authlib.exceptions.MinecraftClientException;
import java.util.concurrent.TimeUnit;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CompletableFuture;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import java.net.URL;
import javax.annotation.Nullable;
import java.util.List;
import java.security.GeneralSecurityException;
import java.security.spec.InvalidKeySpecException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.KeySpec;
import java.security.KeyFactory;
import java.security.spec.X509EncodedKeySpec;
import java.security.PublicKey;
import java.util.concurrent.ScheduledExecutorService;
import org.slf4j.Logger;

public class YggdrasilServicesKeyInfo implements ServicesKeyInfo
{
    private static final Logger LOGGER;
    private static final ScheduledExecutorService FETCHER_EXECUTOR;
    private static final int KEY_SIZE_BITS = 4096;
    private static final String KEY_ALGORITHM = "RSA";
    private static final String SIGNATURE_ALGORITHM = "SHA1withRSA";
    private static final int REFRESH_INTERVAL_HOURS = 24;
    private static final int BASE_FAILURE_INTERVAL_MINUTES = 5;
    private static final int MAX_BACKOFF_EXPONENT = 6;
    private final PublicKey publicKey;
    
    private YggdrasilServicesKeyInfo(final PublicKey publicKey) {
        this.publicKey = publicKey;
        final String algorithm = publicKey.getAlgorithm();
        if (!algorithm.equals("RSA")) {
            throw new IllegalArgumentException("Expected RSA key, got " + algorithm);
        }
    }
    
    public static ServicesKeyInfo parse(final byte[] keyBytes) {
        try {
            final X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            final KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            final PublicKey publicKey = keyFactory.generatePublic(spec);
            return new YggdrasilServicesKeyInfo(publicKey);
        }
        catch (final NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalArgumentException("Invalid yggdrasil public key!", e);
        }
    }
    
    private static List<ServicesKeyInfo> parseList(@Nullable final List<KeyData> keys) {
        if (keys == null) {
            return List.of();
        }
        return keys.stream().map(data -> parse(data.publicKey.array())).toList();
    }
    
    public static ServicesKeySet get(final URL url, final MinecraftClient client) {
        final CompletableFuture<?> ready = new CompletableFuture<Object>();
        final AtomicReference<ServicesKeySet> keySet = new AtomicReference<ServicesKeySet>();
        YggdrasilServicesKeyInfo.FETCHER_EXECUTOR.execute(new Runnable() {
            private final AtomicInteger failureCount = new AtomicInteger();
            
            @Override
            public void run() {
                final Optional<ServicesKeySet> fetch = YggdrasilServicesKeyInfo.fetch(url, client);
                final AtomicReference val$keySet = keySet;
                Objects.requireNonNull(val$keySet);
                fetch.ifPresent(val$keySet::set);
                ready.complete(null);
                this.reschedule();
            }
            
            private void reschedule() {
                if (keySet.get() == null) {
                    final int backoffExponent = Math.min(this.failureCount.getAndIncrement(), 6);
                    final int delayMinutes = 5 * (1 << backoffExponent);
                    YggdrasilServicesKeyInfo.FETCHER_EXECUTOR.schedule(this, delayMinutes, TimeUnit.MINUTES);
                    return;
                }
                YggdrasilServicesKeyInfo.FETCHER_EXECUTOR.schedule(this, 24L, TimeUnit.HOURS);
            }
        });
        return ServicesKeySet.lazy(() -> {
            ready.join();
            return Objects.requireNonNullElse((ServicesKeySet)keySet.get(), ServicesKeySet.EMPTY);
        });
    }
    
    private static Optional<ServicesKeySet> fetch(final URL url, final MinecraftClient client) {
        KeySetResponse response;
        try {
            response = client.get(url, KeySetResponse.class);
        }
        catch (final MinecraftClientException e) {
            YggdrasilServicesKeyInfo.LOGGER.error("Failed to request yggdrasil public key", e);
            return Optional.empty();
        }
        if (response == null) {
            return Optional.empty();
        }
        try {
            final List<ServicesKeyInfo> profilePropertyKeys = parseList(response.profilePropertyKeys);
            final List<ServicesKeyInfo> playerCertificateKeys = parseList(response.playerCertificateKeys);
            return Optional.of(type -> {
                switch (type) {
                    default: {
                        throw new IncompatibleClassChangeError();
                    }
                    case PROFILE_PROPERTY: {
                        break;
                    }
                    case PROFILE_KEY: {
                        break;
                    }
                }
                return;
            });
        }
        catch (final Exception e2) {
            YggdrasilServicesKeyInfo.LOGGER.error("Received malformed yggdrasil public key data", e2);
            return Optional.empty();
        }
    }
    
    @Override
    public Signature signature() {
        try {
            final Signature signature = Signature.getInstance("SHA1withRSA");
            signature.initVerify(this.publicKey);
            return signature;
        }
        catch (final NoSuchAlgorithmException | InvalidKeyException e) {
            throw new AssertionError("Failed to create signature", e);
        }
    }
    
    @Override
    public int keyBitCount() {
        return 4096;
    }
    
    @Override
    public boolean validateProperty(final Property property) {
        final Signature signature = this.signature();
        byte[] expected;
        try {
            expected = Base64.getDecoder().decode(property.signature());
        }
        catch (final IllegalArgumentException e) {
            YggdrasilServicesKeyInfo.LOGGER.error("Malformed signature encoding on property {}", property, e);
            return false;
        }
        try {
            signature.update(property.value().getBytes());
            return signature.verify(expected);
        }
        catch (final SignatureException e2) {
            YggdrasilServicesKeyInfo.LOGGER.error("Failed to verify signature on property {}", property, e2);
            return false;
        }
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(YggdrasilServicesKeyInfo.class);
        FETCHER_EXECUTOR = Executors.newScheduledThreadPool(1, new ThreadFactoryBuilder().setNameFormat("Yggdrasil Key Fetcher").setDaemon(true).build());
    }
    
    record KeySetResponse(@Nullable @SerializedName("profilePropertyKeys") List<KeyData> profilePropertyKeys, @Nullable @SerializedName("playerCertificateKeys") List<KeyData> playerCertificateKeys) {
        @SerializedName("profilePropertyKeys")
        @Nullable
        public List<KeyData> profilePropertyKeys() {
            return this.profilePropertyKeys;
        }
        
        @SerializedName("playerCertificateKeys")
        @Nullable
        public List<KeyData> playerCertificateKeys() {
            return this.playerCertificateKeys;
        }
    }
    
    record KeyData(@SerializedName("publicKey") ByteBuffer publicKey) {
        @SerializedName("publicKey")
        public ByteBuffer publicKey() {
            return this.publicKey;
        }
    }
}
