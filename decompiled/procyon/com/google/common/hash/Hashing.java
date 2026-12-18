// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.hash;

import java.util.List;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Iterator;
import javax.crypto.spec.SecretKeySpec;
import com.google.common.base.Preconditions;
import java.security.Key;

public final class Hashing
{
    static final int GOOD_FAST_HASH_SEED;
    
    public static HashFunction goodFastHash(final int minimumBits) {
        final int bits = checkPositiveAndMakeMultipleOf32(minimumBits);
        if (bits == 32) {
            return Murmur3_32HashFunction.GOOD_FAST_HASH_32;
        }
        if (bits <= 128) {
            return Murmur3_128HashFunction.GOOD_FAST_HASH_128;
        }
        final int hashFunctionsNeeded = (bits + 127) / 128;
        final HashFunction[] hashFunctions = new HashFunction[hashFunctionsNeeded];
        hashFunctions[0] = Murmur3_128HashFunction.GOOD_FAST_HASH_128;
        int seed = Hashing.GOOD_FAST_HASH_SEED;
        for (int i = 1; i < hashFunctionsNeeded; ++i) {
            seed += 1500450271;
            hashFunctions[i] = murmur3_128(seed);
        }
        return (HashFunction)new Hashing.ConcatenatedHashFunction(hashFunctions, (Hashing.Hashing$1)null);
    }
    
    @Deprecated
    public static HashFunction murmur3_32(final int seed) {
        return (HashFunction)new Murmur3_32HashFunction(seed, false);
    }
    
    @Deprecated
    public static HashFunction murmur3_32() {
        return Murmur3_32HashFunction.MURMUR3_32;
    }
    
    public static HashFunction murmur3_32_fixed(final int seed) {
        return (HashFunction)new Murmur3_32HashFunction(seed, true);
    }
    
    public static HashFunction murmur3_32_fixed() {
        return Murmur3_32HashFunction.MURMUR3_32_FIXED;
    }
    
    public static HashFunction murmur3_128(final int seed) {
        return (HashFunction)new Murmur3_128HashFunction(seed);
    }
    
    public static HashFunction murmur3_128() {
        return Murmur3_128HashFunction.MURMUR3_128;
    }
    
    public static HashFunction sipHash24() {
        return SipHashFunction.SIP_HASH_24;
    }
    
    public static HashFunction sipHash24(final long k0, final long k1) {
        return (HashFunction)new SipHashFunction(2, 4, k0, k1);
    }
    
    @Deprecated
    public static HashFunction md5() {
        return Md5Holder.MD5;
    }
    
    @Deprecated
    public static HashFunction sha1() {
        return Hashing.Sha1Holder.SHA_1;
    }
    
    public static HashFunction sha256() {
        return Sha256Holder.SHA_256;
    }
    
    public static HashFunction sha384() {
        return Hashing.Sha384Holder.SHA_384;
    }
    
    public static HashFunction sha512() {
        return Hashing.Sha512Holder.SHA_512;
    }
    
    public static HashFunction hmacMd5(final Key key) {
        return (HashFunction)new MacHashFunction("HmacMD5", key, hmacToString("hmacMd5", key));
    }
    
    public static HashFunction hmacMd5(final byte[] key) {
        return hmacMd5(new SecretKeySpec(Preconditions.checkNotNull(key), "HmacMD5"));
    }
    
    public static HashFunction hmacSha1(final Key key) {
        return (HashFunction)new MacHashFunction("HmacSHA1", key, hmacToString("hmacSha1", key));
    }
    
    public static HashFunction hmacSha1(final byte[] key) {
        return hmacSha1(new SecretKeySpec(Preconditions.checkNotNull(key), "HmacSHA1"));
    }
    
    public static HashFunction hmacSha256(final Key key) {
        return (HashFunction)new MacHashFunction("HmacSHA256", key, hmacToString("hmacSha256", key));
    }
    
    public static HashFunction hmacSha256(final byte[] key) {
        return hmacSha256(new SecretKeySpec(Preconditions.checkNotNull(key), "HmacSHA256"));
    }
    
    public static HashFunction hmacSha512(final Key key) {
        return (HashFunction)new MacHashFunction("HmacSHA512", key, hmacToString("hmacSha512", key));
    }
    
    public static HashFunction hmacSha512(final byte[] key) {
        return hmacSha512(new SecretKeySpec(Preconditions.checkNotNull(key), "HmacSHA512"));
    }
    
    private static String hmacToString(final String methodName, final Key key) {
        return "Hashing." + methodName + "(Key[algorithm=" + key.getAlgorithm() + ", format=" + key.getFormat() + "])";
    }
    
    public static HashFunction crc32c() {
        return Hashing.Crc32CSupplier.HASH_FUNCTION;
    }
    
    public static HashFunction crc32() {
        return Hashing.ChecksumType.CRC_32.hashFunction;
    }
    
    public static HashFunction adler32() {
        return Hashing.ChecksumType.ADLER_32.hashFunction;
    }
    
    public static HashFunction farmHashFingerprint64() {
        return FarmHashFingerprint64.FARMHASH_FINGERPRINT_64;
    }
    
    public static HashFunction fingerprint2011() {
        return Fingerprint2011.FINGERPRINT_2011;
    }
    
    public static int consistentHash(final HashCode hashCode, final int buckets) {
        return consistentHash(hashCode.padToLong(), buckets);
    }
    
    public static int consistentHash(final long input, final int buckets) {
        Preconditions.checkArgument(buckets > 0, "buckets must be positive: %s", buckets);
        final Hashing.LinearCongruentialGenerator generator = new Hashing.LinearCongruentialGenerator(input);
        int candidate = 0;
        while (true) {
            final int next = (int)((candidate + 1) / generator.nextDouble());
            if (next < 0 || next >= buckets) {
                break;
            }
            candidate = next;
        }
        return candidate;
    }
    
    public static HashCode combineOrdered(final Iterable<HashCode> hashCodes) {
        final Iterator<HashCode> iterator = hashCodes.iterator();
        Preconditions.checkArgument(iterator.hasNext(), (Object)"Must be at least 1 hash code to combine.");
        final int bits = iterator.next().bits();
        final byte[] resultBytes = new byte[bits / 8];
        for (final HashCode hashCode : hashCodes) {
            final byte[] nextBytes = hashCode.asBytes();
            Preconditions.checkArgument(nextBytes.length == resultBytes.length, (Object)"All hashcodes must have the same bit length.");
            for (int i = 0; i < nextBytes.length; ++i) {
                resultBytes[i] = (byte)(resultBytes[i] * 37 ^ nextBytes[i]);
            }
        }
        return HashCode.fromBytesNoCopy(resultBytes);
    }
    
    public static HashCode combineUnordered(final Iterable<HashCode> hashCodes) {
        final Iterator<HashCode> iterator = hashCodes.iterator();
        Preconditions.checkArgument(iterator.hasNext(), (Object)"Must be at least 1 hash code to combine.");
        final byte[] resultBytes = new byte[iterator.next().bits() / 8];
        for (final HashCode hashCode : hashCodes) {
            final byte[] nextBytes = hashCode.asBytes();
            Preconditions.checkArgument(nextBytes.length == resultBytes.length, (Object)"All hashcodes must have the same bit length.");
            for (int i = 0; i < nextBytes.length; ++i) {
                final byte[] array = resultBytes;
                final int n = i;
                array[n] += nextBytes[i];
            }
        }
        return HashCode.fromBytesNoCopy(resultBytes);
    }
    
    static int checkPositiveAndMakeMultipleOf32(final int bits) {
        Preconditions.checkArgument(bits > 0, (Object)"Number of bits must be positive");
        return bits + 31 & 0xFFFFFFE0;
    }
    
    public static HashFunction concatenating(final HashFunction first, final HashFunction second, final HashFunction... rest) {
        final List<HashFunction> list = new ArrayList<HashFunction>();
        list.add(first);
        list.add(second);
        Collections.addAll(list, rest);
        return (HashFunction)new Hashing.ConcatenatedHashFunction((HashFunction[])list.toArray(new HashFunction[0]), (Hashing.Hashing$1)null);
    }
    
    public static HashFunction concatenating(final Iterable<HashFunction> hashFunctions) {
        Preconditions.checkNotNull(hashFunctions);
        final List<HashFunction> list = new ArrayList<HashFunction>();
        for (final HashFunction hashFunction : hashFunctions) {
            list.add(hashFunction);
        }
        Preconditions.checkArgument(!list.isEmpty(), "number of hash functions (%s) must be > 0", list.size());
        return (HashFunction)new Hashing.ConcatenatedHashFunction((HashFunction[])list.toArray(new HashFunction[0]), (Hashing.Hashing$1)null);
    }
    
    private Hashing() {
    }
    
    static {
        GOOD_FAST_HASH_SEED = (int)System.currentTimeMillis();
    }
    
    private static final class Md5Holder
    {
        static final HashFunction MD5;
        
        static {
            MD5 = new MessageDigestHashFunction("MD5", "Hashing.md5()");
        }
    }
    
    private static final class Sha256Holder
    {
        static final HashFunction SHA_256;
        
        static {
            SHA_256 = new MessageDigestHashFunction("SHA-256", "Hashing.sha256()");
        }
    }
}
