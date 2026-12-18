// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.jspecify.annotations.NullMarked;

@NullMarked
class ThrowablePropertyRendererFactory
{
    private static final ThrowableRenderer MESSAGE_RENDERER;
    private static final ThrowableRenderer LOCALIZED_MESSAGE_RENDERER;
    private static final Function<Throwable, StackTraceElement> THROWING_METHOD_EXTRACTOR;
    static final ThrowablePropertyRendererFactory INSTANCE;
    private final Map<String, ThrowableRenderer> rendererByPropertyName;
    
    ThrowablePropertyRendererFactory(final Function<Throwable, StackTraceElement> throwingMethodExtractor) {
        this.rendererByPropertyName = createRendererByPropertyName(throwingMethodExtractor);
    }
    
    private static Map<String, ThrowableRenderer> createRendererByPropertyName(final Function<Throwable, StackTraceElement> throwingMethodExtractor) {
        final Map<String, ThrowableRenderer> map = new HashMap<String, ThrowableRenderer>();
        map.put("short.message", ThrowablePropertyRendererFactory.MESSAGE_RENDERER);
        map.put("short.localizedMessage", ThrowablePropertyRendererFactory.LOCALIZED_MESSAGE_RENDERER);
        map.put("short.className", createClassNameRenderer(throwingMethodExtractor));
        map.put("short.methodName", createMethodNameRenderer(throwingMethodExtractor));
        map.put("short.lineNumber", createLineNumberRenderer(throwingMethodExtractor));
        map.put("short.fileName", createFileNameRenderer(throwingMethodExtractor));
        return map;
    }
    
    private static ThrowableRenderer createClassNameRenderer(final Function<Throwable, StackTraceElement> throwingMethodExtractor) {
        return (buffer, throwable, lineSeparator) -> {
            final StackTraceElement throwingMethod = throwingMethodExtractor.apply(throwable);
            if (throwingMethod != null) {
                final String className = throwingMethod.getClassName();
                buffer.append(className);
            }
        };
    }
    
    private static ThrowableRenderer createMethodNameRenderer(final Function<Throwable, StackTraceElement> throwingMethodExtractor) {
        return (buffer, throwable, lineSeparator) -> {
            final StackTraceElement throwingMethod = throwingMethodExtractor.apply(throwable);
            if (throwingMethod != null) {
                final String methodName = throwingMethod.getMethodName();
                buffer.append(methodName);
            }
        };
    }
    
    private static ThrowableRenderer createLineNumberRenderer(final Function<Throwable, StackTraceElement> throwingMethodExtractor) {
        return (buffer, throwable, lineSeparator) -> {
            final StackTraceElement throwingMethod = throwingMethodExtractor.apply(throwable);
            if (throwingMethod != null) {
                final int lineNumber = throwingMethod.getLineNumber();
                buffer.append(lineNumber);
            }
        };
    }
    
    private static ThrowableRenderer createFileNameRenderer(final Function<Throwable, StackTraceElement> throwingMethodExtractor) {
        return (buffer, throwable, lineSeparator) -> {
            final StackTraceElement throwingMethod = throwingMethodExtractor.apply(throwable);
            if (throwingMethod != null) {
                final String fileName = throwingMethod.getFileName();
                buffer.append(fileName);
            }
        };
    }
    
    final ThrowableRenderer createPropertyRenderer(final String[] options) {
        if (options != null && options.length > 0) {
            final String propertyName = options[0];
            return this.rendererByPropertyName.get(propertyName);
        }
        return null;
    }
    
    static {
        MESSAGE_RENDERER = ((buffer, throwable, lineSeparator) -> {
            final String message = throwable.getMessage();
            buffer.append(message);
            return;
        });
        LOCALIZED_MESSAGE_RENDERER = ((buffer, throwable, lineSeparator) -> {
            final String localizedMessage = throwable.getLocalizedMessage();
            buffer.append(localizedMessage);
            return;
        });
        THROWING_METHOD_EXTRACTOR = (throwable -> {
            final StackTraceElement[] stackTraceElements = throwable.getStackTrace();
            return (stackTraceElements != null && stackTraceElements.length > 0) ? stackTraceElements[0] : null;
        });
        INSTANCE = new ThrowablePropertyRendererFactory(ThrowablePropertyRendererFactory.THROWING_METHOD_EXTRACTOR);
    }
}
