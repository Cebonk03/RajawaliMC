// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3;

import java.util.concurrent.ThreadLocalRandom;
import java.security.NoSuchAlgorithmException;
import org.apache.commons.lang3.exception.UncheckedException;
import java.security.SecureRandom;
import java.util.Random;
import java.util.function.Supplier;

public class RandomUtils
{
    private static RandomUtils INSECURE;
    private static RandomUtils SECURE;
    private static final Supplier<Random> SECURE_STRONG_SUPPLIER;
    private static RandomUtils SECURE_STRONG;
    private static final ThreadLocal<SecureRandom> SECURE_RANDOM_STRONG;
    private final Supplier<Random> random;
    
    public static RandomUtils insecure() {
        return RandomUtils.INSECURE;
    }
    
    @Deprecated
    public static boolean nextBoolean() {
        return secure().randomBoolean();
    }
    
    @Deprecated
    public static byte[] nextBytes(final int count) {
        return secure().randomBytes(count);
    }
    
    @Deprecated
    public static double nextDouble() {
        return secure().randomDouble();
    }
    
    @Deprecated
    public static double nextDouble(final double startInclusive, final double endExclusive) {
        return secure().randomDouble(startInclusive, endExclusive);
    }
    
    @Deprecated
    public static float nextFloat() {
        return secure().randomFloat();
    }
    
    @Deprecated
    public static float nextFloat(final float startInclusive, final float endExclusive) {
        return secure().randomFloat(startInclusive, endExclusive);
    }
    
    @Deprecated
    public static int nextInt() {
        return secure().randomInt();
    }
    
    @Deprecated
    public static int nextInt(final int startInclusive, final int endExclusive) {
        return secure().randomInt(startInclusive, endExclusive);
    }
    
    @Deprecated
    public static long nextLong() {
        return secure().randomLong();
    }
    
    @Deprecated
    public static long nextLong(final long startInclusive, final long endExclusive) {
        return secure().randomLong(startInclusive, endExclusive);
    }
    
    public static RandomUtils secure() {
        return RandomUtils.SECURE;
    }
    
    static SecureRandom secureRandom() {
        return RandomUtils.SECURE_RANDOM_STRONG.get();
    }
    
    public static RandomUtils secureStrong() {
        return RandomUtils.SECURE_STRONG;
    }
    
    @Deprecated
    public RandomUtils() {
        this(RandomUtils.SECURE_STRONG_SUPPLIER);
    }
    
    private RandomUtils(final Supplier<Random> random) {
        this.random = random;
    }
    
    Random random() {
        return this.random.get();
    }
    
    public boolean randomBoolean() {
        return this.random().nextBoolean();
    }
    
    public byte[] randomBytes(final int count) {
        Validate.isTrue(count >= 0, "Count cannot be negative.", new Object[0]);
        final byte[] result = new byte[count];
        this.random().nextBytes(result);
        return result;
    }
    
    public double randomDouble() {
        return this.randomDouble(0.0, Double.MAX_VALUE);
    }
    
    public double randomDouble(final double startInclusive, final double endExclusive) {
        Validate.isTrue(endExclusive >= startInclusive, "Start value must be smaller or equal to end value.", new Object[0]);
        Validate.isTrue(startInclusive >= 0.0, "Both range values must be non-negative.", new Object[0]);
        if (startInclusive == endExclusive) {
            return startInclusive;
        }
        return startInclusive + (endExclusive - startInclusive) * this.random().nextDouble();
    }
    
    public float randomFloat() {
        return this.randomFloat(0.0f, Float.MAX_VALUE);
    }
    
    public float randomFloat(final float startInclusive, final float endExclusive) {
        Validate.isTrue(endExclusive >= startInclusive, "Start value must be smaller or equal to end value.", new Object[0]);
        Validate.isTrue(startInclusive >= 0.0f, "Both range values must be non-negative.", new Object[0]);
        if (startInclusive == endExclusive) {
            return startInclusive;
        }
        return startInclusive + (endExclusive - startInclusive) * this.random().nextFloat();
    }
    
    public int randomInt() {
        return this.randomInt(0, Integer.MAX_VALUE);
    }
    
    public int randomInt(final int startInclusive, final int endExclusive) {
        Validate.isTrue(endExclusive >= startInclusive, "Start value must be smaller or equal to end value.", new Object[0]);
        Validate.isTrue(startInclusive >= 0, "Both range values must be non-negative.", new Object[0]);
        if (startInclusive == endExclusive) {
            return startInclusive;
        }
        return startInclusive + this.random().nextInt(endExclusive - startInclusive);
    }
    
    public long randomLong() {
        return this.randomLong(Long.MAX_VALUE);
    }
    
    private long randomLong(final long n) {
        long bits;
        long val;
        do {
            bits = this.random().nextLong() >>> 1;
            val = bits % n;
        } while (bits - val + n - 1L < 0L);
        return val;
    }
    
    public long randomLong(final long startInclusive, final long endExclusive) {
        Validate.isTrue(endExclusive >= startInclusive, "Start value must be smaller or equal to end value.", new Object[0]);
        Validate.isTrue(startInclusive >= 0L, "Both range values must be non-negative.", new Object[0]);
        if (startInclusive == endExclusive) {
            return startInclusive;
        }
        return startInclusive + this.randomLong(endExclusive - startInclusive);
    }
    
    @Override
    public String toString() {
        return "RandomUtils [random=" + this.random() + "]";
    }
    
    static {
        RandomUtils.INSECURE = new RandomUtils((Supplier<Random>)ThreadLocalRandom::current);
        RandomUtils.SECURE = new RandomUtils((Supplier<Random>)SecureRandom::new);
        SECURE_STRONG_SUPPLIER = (() -> RandomUtils.SECURE_RANDOM_STRONG.get());
        RandomUtils.SECURE_STRONG = new RandomUtils(RandomUtils.SECURE_STRONG_SUPPLIER);
        SECURE_RANDOM_STRONG = ThreadLocal.withInitial(() -> {
            try {
                return SecureRandom.getInstanceStrong();
            }
            catch (final NoSuchAlgorithmException e) {
                throw new UncheckedException(e);
            }
        });
    }
}
