// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.message;

import java.io.Serializable;
import org.apache.logging.log4j.status.StatusLogger;
import java.time.ZoneId;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Collection;
import java.util.Map;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import org.apache.logging.log4j.util.StringBuilders;
import java.util.Set;
import org.apache.logging.log4j.Logger;
import java.time.format.DateTimeFormatter;

final class ParameterFormatter
{
    static final String RECURSION_PREFIX = "[...";
    static final String RECURSION_SUFFIX = "...]";
    static final String ERROR_PREFIX = "[!!!";
    static final String ERROR_SEPARATOR = "=>";
    static final String ERROR_MSG_SEPARATOR = ":";
    static final String ERROR_SUFFIX = "!!!]";
    private static final char DELIM_START = '{';
    private static final char DELIM_STOP = '}';
    private static final char ESCAPE_CHAR = '\\';
    private static final DateTimeFormatter DATE_FORMATTER;
    private static final Logger STATUS_LOGGER;
    
    private ParameterFormatter() {
    }
    
    static MessagePatternAnalysis analyzePattern(final String pattern, final int argCount) {
        final MessagePatternAnalysis analysis = new MessagePatternAnalysis();
        analyzePattern(pattern, argCount, analysis);
        return analysis;
    }
    
    static void analyzePattern(final String pattern, final int argCount, final MessagePatternAnalysis analysis) {
        final int l;
        if (pattern == null || (l = pattern.length()) < 2) {
            analysis.placeholderCount = 0;
            return;
        }
        boolean escaped = false;
        analysis.placeholderCount = 0;
        analysis.escapedCharFound = false;
        for (int i = 0; i < l - 1; ++i) {
            final char c = pattern.charAt(i);
            if (c == '\\') {
                analysis.escapedCharFound = true;
                escaped = !escaped;
            }
            else if (escaped) {
                escaped = false;
            }
            else if (c == '{' && pattern.charAt(i + 1) == '}') {
                if (argCount < 0 || analysis.placeholderCount < argCount) {
                    analysis.ensurePlaceholderCharIndicesCapacity(argCount);
                    analysis.placeholderCharIndices[analysis.placeholderCount++] = i++;
                }
                else {
                    ++analysis.placeholderCount;
                    ++i;
                }
            }
        }
    }
    
    static String format(final String pattern, final Object[] args, final int argCount) {
        final StringBuilder result = new StringBuilder();
        final MessagePatternAnalysis analysis = analyzePattern(pattern, argCount);
        formatMessage(result, pattern, args, argCount, analysis);
        return result.toString();
    }
    
    static void formatMessage(final StringBuilder buffer, final String pattern, final Object[] args, final int argCount, final MessagePatternAnalysis analysis) {
        if (pattern == null || args == null || analysis.placeholderCount == 0) {
            buffer.append(pattern);
            return;
        }
        if (analysis.placeholderCount != argCount) {
            final int noThrowableArgCount = (argCount < 1) ? 0 : (argCount - ((args[argCount - 1] instanceof Throwable) ? 1 : 0));
            if (analysis.placeholderCount != noThrowableArgCount) {
                ParameterFormatter.STATUS_LOGGER.warn("found {} argument placeholders, but provided {} for pattern `{}`", (Object)analysis.placeholderCount, argCount, pattern);
            }
        }
        if (analysis.escapedCharFound) {
            formatMessageContainingEscapes(buffer, pattern, args, argCount, analysis);
        }
        else {
            formatMessageContainingNoEscapes(buffer, pattern, args, argCount, analysis);
        }
    }
    
    private static void formatMessageContainingNoEscapes(final StringBuilder buffer, final String pattern, final Object[] args, final int argCount, final MessagePatternAnalysis analysis) {
        int precedingTextStartIndex = 0;
        for (int argLimit = Math.min(analysis.placeholderCount, argCount), argIndex = 0; argIndex < argLimit; ++argIndex) {
            final int placeholderCharIndex = analysis.placeholderCharIndices[argIndex];
            buffer.append(pattern, precedingTextStartIndex, placeholderCharIndex);
            recursiveDeepToString(args[argIndex], buffer);
            precedingTextStartIndex = placeholderCharIndex + 2;
        }
        buffer.append(pattern, precedingTextStartIndex, pattern.length());
    }
    
    private static void formatMessageContainingEscapes(final StringBuilder buffer, final String pattern, final Object[] args, final int argCount, final MessagePatternAnalysis analysis) {
        int precedingTextStartIndex = 0;
        for (int argLimit = Math.min(analysis.placeholderCount, argCount), argIndex = 0; argIndex < argLimit; ++argIndex) {
            final int placeholderCharIndex = analysis.placeholderCharIndices[argIndex];
            copyMessagePatternContainingEscapes(buffer, pattern, precedingTextStartIndex, placeholderCharIndex);
            recursiveDeepToString(args[argIndex], buffer);
            precedingTextStartIndex = placeholderCharIndex + 2;
        }
        copyMessagePatternContainingEscapes(buffer, pattern, precedingTextStartIndex, pattern.length());
    }
    
    private static void copyMessagePatternContainingEscapes(final StringBuilder buffer, final String pattern, final int startIndex, final int endIndex) {
        boolean escaped = false;
        for (int i = startIndex; i < endIndex; ++i) {
            final char c = pattern.charAt(i);
            if (c == '\\') {
                if (escaped) {
                    escaped = false;
                }
                else {
                    escaped = true;
                    buffer.append(c);
                }
            }
            else if (escaped) {
                if (c == '{' && pattern.charAt(i + 1) == '}') {
                    buffer.setLength();
                    buffer.append("{}");
                    ++i;
                }
                else {
                    buffer.append(c);
                }
                escaped = false;
            }
            else {
                buffer.append(c);
            }
        }
    }
    
    static String deepToString(final Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof String) {
            return (String)o;
        }
        if (o instanceof Integer) {
            return Integer.toString((int)o);
        }
        if (o instanceof Long) {
            return Long.toString((long)o);
        }
        if (o instanceof Double) {
            return Double.toString((double)o);
        }
        if (o instanceof Boolean) {
            return Boolean.toString((boolean)o);
        }
        if (o instanceof Character) {
            return Character.toString((char)o);
        }
        if (o instanceof Short) {
            return Short.toString((short)o);
        }
        if (o instanceof Float) {
            return Float.toString((float)o);
        }
        if (o instanceof Byte) {
            return Byte.toString((byte)o);
        }
        final StringBuilder str = new StringBuilder();
        recursiveDeepToString(o, str);
        return str.toString();
    }
    
    static void recursiveDeepToString(final Object o, final StringBuilder str) {
        recursiveDeepToString(o, str, null);
    }
    
    private static void recursiveDeepToString(final Object o, final StringBuilder str, final Set<Object> dejaVu) {
        if (appendSpecialTypes(o, str)) {
            return;
        }
        if (isMaybeRecursive(o)) {
            appendPotentiallyRecursiveValue(o, str, dejaVu);
        }
        else {
            tryObjectToString(o, str);
        }
    }
    
    private static boolean appendSpecialTypes(final Object o, final StringBuilder str) {
        return StringBuilders.appendSpecificTypes(str, o) || appendDate(o, str);
    }
    
    private static boolean appendDate(final Object o, final StringBuilder str) {
        if (!(o instanceof Date)) {
            return false;
        }
        ParameterFormatter.DATE_FORMATTER.formatTo(((Date)o).toInstant(), str);
        return true;
    }
    
    private static boolean isMaybeRecursive(final Object o) {
        return o.getClass().isArray() || o instanceof Map || o instanceof Collection;
    }
    
    private static void appendPotentiallyRecursiveValue(final Object o, final StringBuilder str, final Set<Object> dejaVu) {
        final Class<?> oClass = o.getClass();
        if (oClass.isArray()) {
            appendArray(o, str, dejaVu, oClass);
        }
        else if (o instanceof Map) {
            appendMap(o, str, dejaVu);
        }
        else {
            if (!(o instanceof Collection)) {
                throw new IllegalArgumentException("was expecting a container, found " + oClass);
            }
            appendCollection(o, str, dejaVu);
        }
    }
    
    private static void appendArray(final Object o, final StringBuilder str, final Set<Object> dejaVu, final Class<?> oClass) {
        if (oClass == byte[].class) {
            appendArray((byte[])o, str);
        }
        else if (oClass == short[].class) {
            appendArray((short[])o, str);
        }
        else if (oClass == int[].class) {
            appendArray((int[])o, str);
        }
        else if (oClass == long[].class) {
            appendArray((long[])o, str);
        }
        else if (oClass == float[].class) {
            appendArray((float[])o, str);
        }
        else if (oClass == double[].class) {
            appendArray((double[])o, str);
        }
        else if (oClass == boolean[].class) {
            appendArray((boolean[])o, str);
        }
        else if (oClass == char[].class) {
            appendArray((char[])o, str);
        }
        else {
            final Set<Object> effectiveDejaVu = getOrCreateDejaVu(dejaVu);
            final boolean seen = !effectiveDejaVu.add(o);
            if (seen) {
                final String id = identityToString(o);
                str.append("[...").append(id).append("...]");
            }
            else {
                final Object[] oArray = (Object[])o;
                str.append('[');
                boolean first = true;
                for (final Object current : oArray) {
                    if (first) {
                        first = false;
                    }
                    else {
                        str.append(", ");
                    }
                    recursiveDeepToString(current, str, cloneDejaVu(effectiveDejaVu));
                }
                str.append(']');
            }
        }
    }
    
    private static void appendMap(final Object o, final StringBuilder str, final Set<Object> dejaVu) {
        final Set<Object> effectiveDejaVu = getOrCreateDejaVu(dejaVu);
        final boolean seen = !effectiveDejaVu.add(o);
        if (seen) {
            final String id = identityToString(o);
            str.append("[...").append(id).append("...]");
        }
        else {
            final Map<?, ?> oMap = (Map<?, ?>)o;
            str.append('{');
            boolean isFirst = true;
            for (final Map.Entry<?, ?> entry : oMap.entrySet()) {
                if (isFirst) {
                    isFirst = false;
                }
                else {
                    str.append(", ");
                }
                final Object key = entry.getKey();
                final Object value = entry.getValue();
                recursiveDeepToString(key, str, cloneDejaVu(effectiveDejaVu));
                str.append('=');
                recursiveDeepToString(value, str, cloneDejaVu(effectiveDejaVu));
            }
            str.append('}');
        }
    }
    
    private static void appendCollection(final Object o, final StringBuilder str, final Set<Object> dejaVu) {
        final Set<Object> effectiveDejaVu = getOrCreateDejaVu(dejaVu);
        final boolean seen = !effectiveDejaVu.add(o);
        if (seen) {
            final String id = identityToString(o);
            str.append("[...").append(id).append("...]");
        }
        else {
            final Collection<?> oCol = (Collection<?>)o;
            str.append('[');
            boolean isFirst = true;
            for (final Object anOCol : oCol) {
                if (isFirst) {
                    isFirst = false;
                }
                else {
                    str.append(", ");
                }
                recursiveDeepToString(anOCol, str, cloneDejaVu(effectiveDejaVu));
            }
            str.append(']');
        }
    }
    
    private static Set<Object> getOrCreateDejaVu(final Set<Object> dejaVu) {
        return (dejaVu == null) ? createDejaVu() : dejaVu;
    }
    
    private static Set<Object> createDejaVu() {
        return Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
    }
    
    private static Set<Object> cloneDejaVu(final Set<Object> dejaVu) {
        final Set<Object> clonedDejaVu = createDejaVu();
        clonedDejaVu.addAll(dejaVu);
        return clonedDejaVu;
    }
    
    private static void tryObjectToString(final Object o, final StringBuilder str) {
        try {
            str.append(o.toString());
        }
        catch (final Throwable t) {
            handleErrorInObjectToString(o, str, t);
        }
    }
    
    private static void handleErrorInObjectToString(final Object o, final StringBuilder str, final Throwable t) {
        str.append("[!!!");
        str.append(identityToString(o));
        str.append("=>");
        final String msg = t.getMessage();
        final String className = t.getClass().getName();
        str.append(className);
        if (!className.equals(msg)) {
            str.append(":");
            str.append(msg);
        }
        str.append("!!!]");
    }
    
    static String identityToString(final Object obj) {
        if (obj == null) {
            return null;
        }
        return obj.getClass().getName() + '@' + Integer.toHexString(System.identityHashCode(obj));
    }
    
    private static void appendArray(final byte[] a, final StringBuilder str) {
        final int len = a.length;
        if (len == 0) {
            str.append("[]");
            return;
        }
        str.append('[').append(a[0]);
        for (int i = 1; i < len; ++i) {
            str.append(", ").append(a[i]);
        }
        str.append(']');
    }
    
    private static void appendArray(final short[] a, final StringBuilder str) {
        final int len = a.length;
        if (len == 0) {
            str.append("[]");
            return;
        }
        str.append('[').append(a[0]);
        for (int i = 1; i < len; ++i) {
            str.append(", ").append(a[i]);
        }
        str.append(']');
    }
    
    static void appendArray(final int[] a, final StringBuilder str) {
        final int len = a.length;
        if (len == 0) {
            str.append("[]");
            return;
        }
        str.append('[').append(a[0]);
        for (int i = 1; i < len; ++i) {
            str.append(", ").append(a[i]);
        }
        str.append(']');
    }
    
    private static void appendArray(final long[] a, final StringBuilder str) {
        final int len = a.length;
        if (len == 0) {
            str.append("[]");
            return;
        }
        str.append('[').append(a[0]);
        for (int i = 1; i < len; ++i) {
            str.append(", ").append(a[i]);
        }
        str.append(']');
    }
    
    private static void appendArray(final float[] a, final StringBuilder str) {
        final int len = a.length;
        if (len == 0) {
            str.append("[]");
            return;
        }
        str.append('[').append(a[0]);
        for (int i = 1; i < len; ++i) {
            str.append(", ").append(a[i]);
        }
        str.append(']');
    }
    
    private static void appendArray(final double[] a, final StringBuilder str) {
        final int len = a.length;
        if (len == 0) {
            str.append("[]");
            return;
        }
        str.append('[').append(a[0]);
        for (int i = 1; i < len; ++i) {
            str.append(", ").append(a[i]);
        }
        str.append(']');
    }
    
    private static void appendArray(final boolean[] a, final StringBuilder str) {
        final int len = a.length;
        if (len == 0) {
            str.append("[]");
            return;
        }
        str.append('[').append(a[0]);
        for (int i = 1; i < len; ++i) {
            str.append(", ").append(a[i]);
        }
        str.append(']');
    }
    
    private static void appendArray(final char[] a, final StringBuilder str) {
        final int len = a.length;
        if (len == 0) {
            str.append("[]");
            return;
        }
        str.append('[').append(a[0]);
        for (int i = 1; i < len; ++i) {
            str.append(", ").append(a[i]);
        }
        str.append(']');
    }
    
    static {
        DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ").withZone(ZoneId.systemDefault());
        STATUS_LOGGER = StatusLogger.getLogger();
    }
    
    static final class MessagePatternAnalysis implements Serializable
    {
        private static final long serialVersionUID = -5974082575968329887L;
        private static final int PLACEHOLDER_CHAR_INDEX_BUFFER_INITIAL_SIZE = 8;
        private static final int PLACEHOLDER_CHAR_INDEX_BUFFER_SIZE_INCREMENT = 8;
        int placeholderCount;
        int[] placeholderCharIndices;
        boolean escapedCharFound;
        
        private void ensurePlaceholderCharIndicesCapacity(final int argCount) {
            if (this.placeholderCharIndices == null) {
                final int length = Math.max(argCount, 8);
                this.placeholderCharIndices = new int[length];
            }
            else if (this.placeholderCount >= this.placeholderCharIndices.length) {
                final int newLength = (argCount > 0) ? argCount : Math.addExact(this.placeholderCharIndices.length, 8);
                final int[] newPlaceholderCharIndices = new int[newLength];
                System.arraycopy(this.placeholderCharIndices, 0, newPlaceholderCharIndices, 0, this.placeholderCount);
                this.placeholderCharIndices = newPlaceholderCharIndices;
            }
        }
    }
}
