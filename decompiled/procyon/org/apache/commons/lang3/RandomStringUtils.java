// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3;

import java.util.Random;
import java.util.function.Supplier;

public class RandomStringUtils
{
    private static final Supplier<RandomUtils> SECURE_SUPPLIER;
    private static RandomStringUtils INSECURE;
    private static RandomStringUtils SECURE;
    private static RandomStringUtils SECURE_STRONG;
    private static final char[] ALPHANUMERICAL_CHARS;
    private static final int ASCII_0 = 48;
    private static final int ASCII_9 = 57;
    private static final int ASCII_A = 65;
    private static final int ASCII_z = 122;
    private static final int CACHE_PADDING_BITS = 3;
    private static final int BITS_TO_BYTES_DIVISOR = 5;
    private static final int BASE_CACHE_SIZE_PADDING = 10;
    private final Supplier<RandomUtils> random;
    
    public static RandomStringUtils insecure() {
        return RandomStringUtils.INSECURE;
    }
    
    @Deprecated
    public static String random(final int count) {
        return secure().next(count);
    }
    
    @Deprecated
    public static String random(final int count, final boolean letters, final boolean numbers) {
        return secure().next(count, letters, numbers);
    }
    
    @Deprecated
    public static String random(final int count, final char... chars) {
        return secure().next(count, chars);
    }
    
    @Deprecated
    public static String random(final int count, final int start, final int end, final boolean letters, final boolean numbers) {
        return secure().next(count, start, end, letters, numbers);
    }
    
    @Deprecated
    public static String random(final int count, final int start, final int end, final boolean letters, final boolean numbers, final char... chars) {
        return secure().next(count, start, end, letters, numbers, chars);
    }
    
    public static String random(int count, int start, int end, final boolean letters, final boolean numbers, final char[] chars, final Random random) {
        if (count == 0) {
            return "";
        }
        if (count < 0) {
            throw new IllegalArgumentException("Requested random string length " + count + " is less than 0.");
        }
        if (chars != null && chars.length == 0) {
            throw new IllegalArgumentException("The chars array must not be empty");
        }
        if (start == 0 && end == 0) {
            if (chars != null) {
                end = chars.length;
            }
            else if (!letters && !numbers) {
                end = 1114111;
            }
            else {
                end = 123;
                start = 32;
            }
        }
        else {
            if (end <= start) {
                throw new IllegalArgumentException("Parameter end (" + end + ") must be greater than start (" + start + ")");
            }
            if (start < 0 || end < 0) {
                throw new IllegalArgumentException("Character positions MUST be >= 0");
            }
        }
        if (end > 1114111) {
            end = 1114111;
        }
        if (chars == null && end <= 127) {
            if (letters && numbers && start <= 48 && end >= 123) {
                return random(count, 0, 0, false, false, RandomStringUtils.ALPHANUMERICAL_CHARS, random);
            }
            if ((numbers && end <= 48) || (letters && end <= 65)) {
                throw new IllegalArgumentException("Parameter end (" + end + ") must be greater then (" + 48 + ") for generating digits or greater then (" + 65 + ") for generating letters.");
            }
            if (letters && numbers) {
                start = Math.max(48, start);
                end = Math.min(123, end);
            }
            else if (numbers) {
                start = Math.max(48, start);
                end = Math.min(58, end);
            }
            else if (letters) {
                start = Math.max(65, start);
                end = Math.min(123, end);
            }
        }
        final StringBuilder builder = new StringBuilder(count);
        final int gap = end - start;
        final int gapBits = 32 - Integer.numberOfLeadingZeros(gap);
        final long desiredCacheSize = (count * (long)gapBits + 3L) / 5L + 10L;
        final int cacheSize = (int)Math.min(desiredCacheSize, 429496739L);
        final CachedRandomBits arb = new CachedRandomBits(cacheSize, random);
        while (count-- != 0) {
            final int randomValue = arb.nextBits(gapBits) + start;
            if (randomValue >= end) {
                ++count;
            }
            else {
                int codePoint;
                if (chars == null) {
                    codePoint = randomValue;
                    switch (Character.getType(codePoint)) {
                        case 0:
                        case 18:
                        case 19: {
                            ++count;
                            continue;
                        }
                    }
                }
                else {
                    codePoint = chars[randomValue];
                }
                final int numberOfChars = Character.charCount(codePoint);
                if (count == 0 && numberOfChars > 1) {
                    ++count;
                }
                else if ((letters && Character.isLetter(codePoint)) || (numbers && Character.isDigit(codePoint)) || (!letters && !numbers)) {
                    builder.appendCodePoint(codePoint);
                    if (numberOfChars != 2) {
                        continue;
                    }
                    --count;
                }
                else {
                    ++count;
                }
            }
        }
        return builder.toString();
    }
    
    @Deprecated
    public static String random(final int count, final String chars) {
        return secure().next(count, chars);
    }
    
    @Deprecated
    public static String randomAlphabetic(final int count) {
        return secure().nextAlphabetic(count);
    }
    
    @Deprecated
    public static String randomAlphabetic(final int minLengthInclusive, final int maxLengthExclusive) {
        return secure().nextAlphabetic(minLengthInclusive, maxLengthExclusive);
    }
    
    @Deprecated
    public static String randomAlphanumeric(final int count) {
        return secure().nextAlphanumeric(count);
    }
    
    @Deprecated
    public static String randomAlphanumeric(final int minLengthInclusive, final int maxLengthExclusive) {
        return secure().nextAlphanumeric(minLengthInclusive, maxLengthExclusive);
    }
    
    @Deprecated
    public static String randomAscii(final int count) {
        return secure().nextAscii(count);
    }
    
    @Deprecated
    public static String randomAscii(final int minLengthInclusive, final int maxLengthExclusive) {
        return secure().nextAscii(minLengthInclusive, maxLengthExclusive);
    }
    
    @Deprecated
    public static String randomGraph(final int count) {
        return secure().nextGraph(count);
    }
    
    @Deprecated
    public static String randomGraph(final int minLengthInclusive, final int maxLengthExclusive) {
        return secure().nextGraph(minLengthInclusive, maxLengthExclusive);
    }
    
    @Deprecated
    public static String randomNumeric(final int count) {
        return secure().nextNumeric(count);
    }
    
    @Deprecated
    public static String randomNumeric(final int minLengthInclusive, final int maxLengthExclusive) {
        return secure().nextNumeric(minLengthInclusive, maxLengthExclusive);
    }
    
    @Deprecated
    public static String randomPrint(final int count) {
        return secure().nextPrint(count);
    }
    
    @Deprecated
    public static String randomPrint(final int minLengthInclusive, final int maxLengthExclusive) {
        return secure().nextPrint(minLengthInclusive, maxLengthExclusive);
    }
    
    public static RandomStringUtils secure() {
        return RandomStringUtils.SECURE;
    }
    
    public static RandomStringUtils secureStrong() {
        return RandomStringUtils.SECURE_STRONG;
    }
    
    @Deprecated
    public RandomStringUtils() {
        this(RandomStringUtils.SECURE_SUPPLIER);
    }
    
    private RandomStringUtils(final Supplier<RandomUtils> random) {
        this.random = random;
    }
    
    public String next(final int count) {
        return this.next(count, false, false);
    }
    
    public String next(final int count, final boolean letters, final boolean numbers) {
        return this.next(count, 0, 0, letters, numbers);
    }
    
    public String next(final int count, final char... chars) {
        if (chars == null) {
            return random(count, 0, 0, false, false, null, this.random());
        }
        return random(count, 0, chars.length, false, false, chars, this.random());
    }
    
    public String next(final int count, final int start, final int end, final boolean letters, final boolean numbers) {
        return random(count, start, end, letters, numbers, null, this.random());
    }
    
    public String next(final int count, final int start, final int end, final boolean letters, final boolean numbers, final char... chars) {
        return random(count, start, end, letters, numbers, chars, this.random());
    }
    
    public String next(final int count, final String chars) {
        if (chars == null) {
            return random(count, 0, 0, false, false, null, this.random());
        }
        return this.next(count, chars.toCharArray());
    }
    
    public String nextAlphabetic(final int count) {
        return this.next(count, true, false);
    }
    
    public String nextAlphabetic(final int minLengthInclusive, final int maxLengthExclusive) {
        return this.nextAlphabetic(this.randomUtils().randomInt(minLengthInclusive, maxLengthExclusive));
    }
    
    public String nextAlphanumeric(final int count) {
        return this.next(count, true, true);
    }
    
    public String nextAlphanumeric(final int minLengthInclusive, final int maxLengthExclusive) {
        return this.nextAlphanumeric(this.randomUtils().randomInt(minLengthInclusive, maxLengthExclusive));
    }
    
    public String nextAscii(final int count) {
        return this.next(count, 32, 127, false, false);
    }
    
    public String nextAscii(final int minLengthInclusive, final int maxLengthExclusive) {
        return this.nextAscii(this.randomUtils().randomInt(minLengthInclusive, maxLengthExclusive));
    }
    
    public String nextGraph(final int count) {
        return this.next(count, 33, 126, false, false);
    }
    
    public String nextGraph(final int minLengthInclusive, final int maxLengthExclusive) {
        return this.nextGraph(this.randomUtils().randomInt(minLengthInclusive, maxLengthExclusive));
    }
    
    public String nextNumeric(final int count) {
        return this.next(count, false, true);
    }
    
    public String nextNumeric(final int minLengthInclusive, final int maxLengthExclusive) {
        return this.nextNumeric(this.randomUtils().randomInt(minLengthInclusive, maxLengthExclusive));
    }
    
    public String nextPrint(final int count) {
        return this.next(count, 32, 126, false, false);
    }
    
    public String nextPrint(final int minLengthInclusive, final int maxLengthExclusive) {
        return this.nextPrint(this.randomUtils().randomInt(minLengthInclusive, maxLengthExclusive));
    }
    
    private Random random() {
        return this.randomUtils().random();
    }
    
    private RandomUtils randomUtils() {
        return this.random.get();
    }
    
    @Override
    public String toString() {
        return "RandomStringUtils [random=" + this.random() + "]";
    }
    
    static {
        SECURE_SUPPLIER = RandomUtils::secure;
        RandomStringUtils.INSECURE = new RandomStringUtils(RandomUtils::insecure);
        RandomStringUtils.SECURE = new RandomStringUtils(RandomStringUtils.SECURE_SUPPLIER);
        RandomStringUtils.SECURE_STRONG = new RandomStringUtils(RandomUtils::secureStrong);
        ALPHANUMERICAL_CHARS = new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' };
    }
}
