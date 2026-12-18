/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import com.google.common.primitives.Longs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.bytes.ByteArrays;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.CryptException;

public class Crypt {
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
    public static final Base64.Encoder MIME_ENCODER = Base64.getMimeEncoder(76, "\n".getBytes(StandardCharsets.UTF_8));
    public static final Codec<PublicKey> PUBLIC_KEY_CODEC = Codec.STRING.comapFlatMap(string -> {
        try {
            return DataResult.success(Crypt.stringToRsaPublicKey(string));
        }
        catch (CryptException var2) {
            return DataResult.error(var2::getMessage);
        }
    }, Crypt::rsaPublicKeyToString);
    public static final Codec<PrivateKey> PRIVATE_KEY_CODEC = Codec.STRING.comapFlatMap(string -> {
        try {
            return DataResult.success(Crypt.stringToPemRsaPrivateKey(string));
        }
        catch (CryptException var2) {
            return DataResult.error(var2::getMessage);
        }
    }, Crypt::pemRsaPrivateKeyToString);
    private static transient /* synthetic */ String UZDzPFQMKC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static SecretKey generateSecretKey() throws CryptException {
        try {
            KeyGenerator instance = KeyGenerator.getInstance(SYMMETRIC_ALGORITHM);
            instance.init(128);
            return instance.generateKey();
        }
        catch (Exception var1) {
            throw new CryptException(var1);
        }
    }

    public static KeyPair generateKeyPair() throws CryptException {
        try {
            KeyPairGenerator instance = KeyPairGenerator.getInstance(ASYMMETRIC_ALGORITHM);
            instance.initialize(1024);
            return instance.generateKeyPair();
        }
        catch (Exception var1) {
            throw new CryptException(var1);
        }
    }

    public static byte[] digestData(String serverId, PublicKey publicKey, SecretKey secretKey) throws CryptException {
        try {
            return Crypt.digestData(serverId.getBytes(BYTE_ENCODING), secretKey.getEncoded(), publicKey.getEncoded());
        }
        catch (Exception var4) {
            throw new CryptException(var4);
        }
    }

    private static byte[] digestData(byte[] ... data) throws Exception {
        MessageDigest instance = MessageDigest.getInstance(HASH_ALGORITHM);
        for (byte[] bytes : data) {
            instance.update(bytes);
        }
        return instance.digest();
    }

    private static <T extends Key> T rsaStringToKey(String keyBase64, String header, String footer, ByteArrayToKeyFunction<T> keyFunction) throws CryptException {
        int index = keyBase64.indexOf(header);
        if (index != -1) {
            int index1 = keyBase64.indexOf(footer, index += header.length());
            keyBase64 = keyBase64.substring(index, index1 + 1);
        }
        try {
            return keyFunction.apply(Base64.getMimeDecoder().decode(keyBase64));
        }
        catch (IllegalArgumentException var6) {
            throw new CryptException(var6);
        }
    }

    public static PrivateKey stringToPemRsaPrivateKey(String keyBase64) throws CryptException {
        return Crypt.rsaStringToKey(keyBase64, PEM_RSA_PRIVATE_KEY_HEADER, PEM_RSA_PRIVATE_KEY_FOOTER, Crypt::byteToPrivateKey);
    }

    public static PublicKey stringToRsaPublicKey(String keyBase64) throws CryptException {
        return Crypt.rsaStringToKey(keyBase64, RSA_PUBLIC_KEY_HEADER, RSA_PUBLIC_KEY_FOOTER, Crypt::byteToPublicKey);
    }

    public static String rsaPublicKeyToString(PublicKey key) {
        if (!ASYMMETRIC_ALGORITHM.equals(key.getAlgorithm())) {
            throw new IllegalArgumentException("Public key must be RSA");
        }
        return "-----BEGIN RSA PUBLIC KEY-----\n" + MIME_ENCODER.encodeToString(key.getEncoded()) + "\n-----END RSA PUBLIC KEY-----\n";
    }

    public static String pemRsaPrivateKeyToString(PrivateKey key) {
        if (!ASYMMETRIC_ALGORITHM.equals(key.getAlgorithm())) {
            throw new IllegalArgumentException("Private key must be RSA");
        }
        return "-----BEGIN RSA PRIVATE KEY-----\n" + MIME_ENCODER.encodeToString(key.getEncoded()) + "\n-----END RSA PRIVATE KEY-----\n";
    }

    private static PrivateKey byteToPrivateKey(byte[] keyBytes) throws CryptException {
        try {
            PKCS8EncodedKeySpec encodedKeySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory instance = KeyFactory.getInstance(ASYMMETRIC_ALGORITHM);
            return instance.generatePrivate(encodedKeySpec);
        }
        catch (Exception var3) {
            throw new CryptException(var3);
        }
    }

    public static PublicKey byteToPublicKey(byte[] encodedKey) throws CryptException {
        try {
            X509EncodedKeySpec encodedKeySpec = new X509EncodedKeySpec(encodedKey);
            KeyFactory instance = KeyFactory.getInstance(ASYMMETRIC_ALGORITHM);
            return instance.generatePublic(encodedKeySpec);
        }
        catch (Exception var3) {
            throw new CryptException(var3);
        }
    }

    public static SecretKey decryptByteToSecretKey(PrivateKey key, byte[] secretKeyEncrypted) throws CryptException {
        byte[] bytes = Crypt.decryptUsingKey(key, secretKeyEncrypted);
        try {
            return new SecretKeySpec(bytes, SYMMETRIC_ALGORITHM);
        }
        catch (Exception var4) {
            throw new CryptException(var4);
        }
    }

    public static byte[] encryptUsingKey(Key key, byte[] data) throws CryptException {
        return Crypt.cipherData(1, key, data);
    }

    public static byte[] decryptUsingKey(Key key, byte[] data) throws CryptException {
        return Crypt.cipherData(2, key, data);
    }

    private static byte[] cipherData(int opMode, Key key, byte[] data) throws CryptException {
        try {
            return Crypt.setupCipher(opMode, key.getAlgorithm(), key).doFinal(data);
        }
        catch (Exception var4) {
            throw new CryptException(var4);
        }
    }

    private static Cipher setupCipher(int opMode, String transformation, Key key) throws Exception {
        Cipher instance = Cipher.getInstance(transformation);
        instance.init(opMode, key);
        return instance;
    }

    public static Cipher getCipher(int opMode, Key key) throws CryptException {
        try {
            Cipher instance = Cipher.getInstance("AES/CFB8/NoPadding");
            instance.init(opMode, key, new IvParameterSpec(key.getEncoded()));
            return instance;
        }
        catch (Exception var3) {
            throw new CryptException(var3);
        }
    }

    static interface ByteArrayToKeyFunction<T extends Key> {
        public T apply(byte[] var1) throws CryptException;
    }

    public static class SaltSupplier {
        private static final SecureRandom secureRandom = new SecureRandom();
        private static transient /* synthetic */ String GtlsAwhBwL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static long getLong() {
            return secureRandom.nextLong();
        }
    }

    public record SaltSignaturePair(long salt, byte[] signature) {
        public static final SaltSignaturePair EMPTY = new SaltSignaturePair(0L, ByteArrays.EMPTY_ARRAY);
        private static transient /* synthetic */ String jcjuydJpok = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public SaltSignaturePair(FriendlyByteBuf buffer) {
            this(buffer.readLong(), buffer.readByteArray());
        }

        public boolean isValid() {
            return this.signature.length > 0;
        }

        public static void write(FriendlyByteBuf buffer, SaltSignaturePair signaturePair) {
            buffer.writeLong(signaturePair.salt);
            buffer.writeByteArray(signaturePair.signature);
        }

        public byte[] saltAsBytes() {
            return Longs.toByteArray(this.salt);
        }
    }
}

