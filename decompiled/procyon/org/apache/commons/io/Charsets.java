// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.io;

import java.util.Collections;
import java.util.Comparator;
import java.util.TreeMap;
import java.nio.charset.UnsupportedCharsetException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import java.util.function.Predicate;
import java.util.Objects;
import java.nio.charset.Charset;
import java.util.SortedMap;

public class Charsets
{
    private static final SortedMap<String, Charset> STANDARD_CHARSET_MAP;
    @Deprecated
    public static final Charset ISO_8859_1;
    @Deprecated
    public static final Charset US_ASCII;
    @Deprecated
    public static final Charset UTF_16;
    @Deprecated
    public static final Charset UTF_16BE;
    @Deprecated
    public static final Charset UTF_16LE;
    @Deprecated
    public static final Charset UTF_8;
    
    public static boolean isAlias(final Charset charset, final String charsetName) {
        if (charsetName != null) {
            if (!charset.name().equalsIgnoreCase(charsetName)) {
                final Stream<Object> stream = charset.aliases().stream();
                Objects.requireNonNull(charsetName);
                if (!stream.anyMatch((Predicate<? super Object>)charsetName::equalsIgnoreCase)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    public static boolean isUTF8(final Charset charset) {
        return isUTF8Alias(toCharset(charset).name());
    }
    
    private static boolean isUTF8Alias(final String charsetName) {
        return isAlias(StandardCharsets.UTF_8, charsetName);
    }
    
    public static SortedMap<String, Charset> requiredCharsets() {
        return Charsets.STANDARD_CHARSET_MAP;
    }
    
    public static Charset toCharset(final Charset charset) {
        return (charset == null) ? Charset.defaultCharset() : charset;
    }
    
    public static Charset toCharset(final Charset charset, final Charset defaultCharset) {
        return (charset == null) ? defaultCharset : charset;
    }
    
    public static Charset toCharset(final String charsetName) throws UnsupportedCharsetException {
        return toCharset(charsetName, Charset.defaultCharset());
    }
    
    public static Charset toCharset(final String charsetName, final Charset defaultCharset) throws UnsupportedCharsetException {
        return (charsetName == null) ? defaultCharset : Charset.forName(charsetName);
    }
    
    public static Charset toCharsetDefault(final String charsetName, final Charset defaultCharset) {
        try {
            return toCharset(charsetName);
        }
        catch (final RuntimeException ignored) {
            return toCharset(defaultCharset);
        }
    }
    
    @Deprecated
    public Charsets() {
    }
    
    static {
        final SortedMap<String, Charset> standardCharsetMap = new TreeMap<String, Charset>(String.CASE_INSENSITIVE_ORDER);
        standardCharsetMap.put(StandardCharsets.ISO_8859_1.name(), StandardCharsets.ISO_8859_1);
        standardCharsetMap.put(StandardCharsets.US_ASCII.name(), StandardCharsets.US_ASCII);
        standardCharsetMap.put(StandardCharsets.UTF_16.name(), StandardCharsets.UTF_16);
        standardCharsetMap.put(StandardCharsets.UTF_16BE.name(), StandardCharsets.UTF_16BE);
        standardCharsetMap.put(StandardCharsets.UTF_16LE.name(), StandardCharsets.UTF_16LE);
        standardCharsetMap.put(StandardCharsets.UTF_8.name(), StandardCharsets.UTF_8);
        STANDARD_CHARSET_MAP = Collections.unmodifiableSortedMap((SortedMap<String, ? extends Charset>)standardCharsetMap);
        ISO_8859_1 = StandardCharsets.ISO_8859_1;
        US_ASCII = StandardCharsets.US_ASCII;
        UTF_16 = StandardCharsets.UTF_16;
        UTF_16BE = StandardCharsets.UTF_16BE;
        UTF_16LE = StandardCharsets.UTF_16LE;
        UTF_8 = StandardCharsets.UTF_8;
    }
}
