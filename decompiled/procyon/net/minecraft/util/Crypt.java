// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.security.SecureRandom;
import it.unimi.dsi.fastutil.bytes.ByteArrays;
import com.google.common.primitives.Longs;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Function;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import com.mojang.serialization.DataResult;
import java.security.spec.AlgorithmParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.security.spec.EncodedKeySpec;
import java.security.spec.KeySpec;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.Key;
import java.security.MessageDigest;
import java.security.KeyPairGenerator;
import java.security.KeyPair;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.PrivateKey;
import java.security.PublicKey;
import com.mojang.serialization.Codec;
import java.util.Base64;

public class Crypt
{
    private static final String SYMMETRIC_ALGORITHM = "AES";
    private static final int SYMMETRIC_BITS = 128;
    private static final String ASYMMETRIC_ALGORITHM = "RSA";
    private static final int ASYMMETRIC_BITS = 1024;
    private static final String BYTE_ENCODING = "ISO_8859_1";
    private static final String HASH_ALGORITHM = "SHA-1";
    public static final String SIGNING_ALGORITHM = "SHA256withRSA";
    public static final int SIGNATURE_BYTES = 256;
    private static final String PEM_RSA_PRIVATE_KEY_HEADER = "-----BEGIN RSA PRIVATE KEY-----";
    private static final String PEM_RSA_PRIVATE_KEY_FOOTER = "-----END RSA PRIVATE KEY-----";
    public static final String RSA_PUBLIC_KEY_HEADER = "-----BEGIN RSA PUBLIC KEY-----";
    private static final String RSA_PUBLIC_KEY_FOOTER = "-----END RSA PUBLIC KEY-----";
    public static final String MIME_LINE_SEPARATOR = "\n";
    public static final Base64.Encoder MIME_ENCODER;
    public static final Codec<PublicKey> PUBLIC_KEY_CODEC;
    public static final Codec<PrivateKey> PRIVATE_KEY_CODEC;
    
    public static SecretKey generateSecretKey() throws CryptException {
        try {
            final KeyGenerator instance = KeyGenerator.getInstance("AES");
            instance.init(128);
            return instance.generateKey();
        }
        catch (final Exception var1) {
            throw new CryptException(var1);
        }
    }
    
    public static KeyPair generateKeyPair() throws CryptException {
        try {
            final KeyPairGenerator instance = KeyPairGenerator.getInstance("RSA");
            instance.initialize(1024);
            return instance.generateKeyPair();
        }
        catch (final Exception var1) {
            throw new CryptException(var1);
        }
    }
    
    public static byte[] digestData(final String serverId, final PublicKey publicKey, final SecretKey secretKey) throws CryptException {
        try {
            return digestData(new byte[][] { serverId.getBytes("ISO_8859_1"), secretKey.getEncoded(), publicKey.getEncoded() });
        }
        catch (final Exception var4) {
            throw new CryptException(var4);
        }
    }
    
    private static byte[] digestData(final byte[]... data) throws Exception {
        final MessageDigest instance = MessageDigest.getInstance("SHA-1");
        for (final byte[] bytes : data) {
            instance.update(bytes);
        }
        return instance.digest();
    }
    
    private static <T extends Key> T rsaStringToKey(String keyBase64, final String header, final String footer, final ByteArrayToKeyFunction<T> keyFunction) throws CryptException {
        int index = keyBase64.indexOf(header);
        if (index != -1) {
            index += header.length();
            final int index2 = keyBase64.indexOf(footer, index);
            keyBase64 = keyBase64.substring(index, index2 + 1);
        }
        try {
            return keyFunction.apply(Base64.getMimeDecoder().decode(keyBase64));
        }
        catch (final IllegalArgumentException var6) {
            throw new CryptException(var6);
        }
    }
    
    public static PrivateKey stringToPemRsaPrivateKey(final String keyBase64) throws CryptException {
        return rsaStringToKey(keyBase64, "-----BEGIN RSA PRIVATE KEY-----", "-----END RSA PRIVATE KEY-----", Crypt::byteToPrivateKey);
    }
    
    public static PublicKey stringToRsaPublicKey(final String keyBase64) throws CryptException {
        return rsaStringToKey(keyBase64, "-----BEGIN RSA PUBLIC KEY-----", "-----END RSA PUBLIC KEY-----", Crypt::byteToPublicKey);
    }
    
    public static String rsaPublicKeyToString(final PublicKey key) {
        if (!"RSA".equals(key.getAlgorithm())) {
            throw new IllegalArgumentException("Public key must be RSA");
        }
        return "-----BEGIN RSA PUBLIC KEY-----\n" + Crypt.MIME_ENCODER.encodeToString(key.getEncoded()) + "\n-----END RSA PUBLIC KEY-----\n";
    }
    
    public static String pemRsaPrivateKeyToString(final PrivateKey key) {
        if (!"RSA".equals(key.getAlgorithm())) {
            throw new IllegalArgumentException("Private key must be RSA");
        }
        return "-----BEGIN RSA PRIVATE KEY-----\n" + Crypt.MIME_ENCODER.encodeToString(key.getEncoded()) + "\n-----END RSA PRIVATE KEY-----\n";
    }
    
    private static PrivateKey byteToPrivateKey(final byte[] keyBytes) throws CryptException {
        try {
            final EncodedKeySpec encodedKeySpec = new PKCS8EncodedKeySpec(keyBytes);
            final KeyFactory instance = KeyFactory.getInstance("RSA");
            return instance.generatePrivate(encodedKeySpec);
        }
        catch (final Exception var3) {
            throw new CryptException(var3);
        }
    }
    
    public static PublicKey byteToPublicKey(final byte[] encodedKey) throws CryptException {
        try {
            final EncodedKeySpec encodedKeySpec = new X509EncodedKeySpec(encodedKey);
            final KeyFactory instance = KeyFactory.getInstance("RSA");
            return instance.generatePublic(encodedKeySpec);
        }
        catch (final Exception var3) {
            throw new CryptException(var3);
        }
    }
    
    public static SecretKey decryptByteToSecretKey(final PrivateKey key, final byte[] secretKeyEncrypted) throws CryptException {
        final byte[] bytes = decryptUsingKey(key, secretKeyEncrypted);
        try {
            return new SecretKeySpec(bytes, "AES");
        }
        catch (final Exception var4) {
            throw new CryptException(var4);
        }
    }
    
    public static byte[] encryptUsingKey(final Key key, final byte[] data) throws CryptException {
        return cipherData(1, key, data);
    }
    
    public static byte[] decryptUsingKey(final Key key, final byte[] data) throws CryptException {
        return cipherData(2, key, data);
    }
    
    private static byte[] cipherData(final int opMode, final Key key, final byte[] data) throws CryptException {
        try {
            return setupCipher(opMode, key.getAlgorithm(), key).doFinal(data);
        }
        catch (final Exception var4) {
            throw new CryptException(var4);
        }
    }
    
    private static Cipher setupCipher(final int opMode, final String transformation, final Key key) throws Exception {
        final Cipher instance = Cipher.getInstance(transformation);
        instance.init(opMode, key);
        return instance;
    }
    
    public static Cipher getCipher(final int opMode, final Key key) throws CryptException {
        try {
            final Cipher instance = Cipher.getInstance("AES/CFB8/NoPadding");
            instance.init(opMode, key, new IvParameterSpec(key.getEncoded()));
            return instance;
        }
        catch (final Exception var3) {
            throw new CryptException(var3);
        }
    }
    
    static {
        MIME_ENCODER = Base64.getMimeEncoder(76, "\n".getBytes(StandardCharsets.UTF_8));
        PUBLIC_KEY_CODEC = Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(stringToRsaPublicKey(string));
            }
            catch (final CryptException var2) {
                final CryptException obj;
                Objects.requireNonNull(obj);
                return DataResult.error(obj::getMessage);
            }
        }, (Function<? super PublicKey, ?>)Crypt::rsaPublicKeyToString);
        PRIVATE_KEY_CODEC = Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(stringToPemRsaPrivateKey(string));
            }
            catch (final CryptException var3) {
                final CryptException obj2;
                Objects.requireNonNull(obj2);
                return DataResult.error(obj2::getMessage);
            }
        }, (Function<? super PrivateKey, ?>)Crypt::pemRsaPrivateKeyToString);
    }
    
    record SaltSignaturePair(long salt, byte[] signature) {
        public static final SaltSignaturePair EMPTY;
        
        public SaltSignaturePair(final FriendlyByteBuf buffer) {
            this(buffer.readLong(), buffer.readByteArray());
        }
        
        public boolean isValid() {
            return this.signature.length > 0;
        }
        
        public static void write(final FriendlyByteBuf buffer, final SaltSignaturePair signaturePair) {
            buffer.writeLong(signaturePair.salt);
            buffer.writeByteArray(signaturePair.signature);
        }
        
        public byte[] saltAsBytes() {
            return Longs.toByteArray(this.salt);
        }
        
        static {
            EMPTY = new SaltSignaturePair(0L, ByteArrays.EMPTY_ARRAY);
        }
    }
    
    public static class SaltSupplier
    {
        private static final SecureRandom secureRandom;
        
        public static long getLong() {
            return SaltSupplier.secureRandom.nextLong();
        }
        
        static {
            secureRandom = new SecureRandom();
        }
    }
    
    interface ByteArrayToKeyFunction<T extends Key>
    {
        T apply(final byte[] p0) throws CryptException;
    }
}
