// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import org.jspecify.annotations.NullMarked;

@NullMarked
class ThrowableStackTraceRenderer<C extends Context> implements ThrowableRenderer
{
    private static final RuntimeException MAX_LINE_COUNT_EXCEEDED;
    private static final String CAUSED_BY_CAPTION = "Caused by: ";
    static final String SUPPRESSED_CAPTION = "Suppressed: ";
    final List<String> ignoredPackageNames;
    final int maxLineCount;
    
    ThrowableStackTraceRenderer(final List<String> ignoredPackageNames, final int maxLineCount) {
        this.ignoredPackageNames = ignoredPackageNames;
        this.maxLineCount = maxLineCount;
    }
    
    @Override
    public final void renderThrowable(final StringBuilder buffer, final Throwable throwable, final String lineSeparator) {
        if (this.maxLineCount > 0) {
            try {
                final C context = this.createContext(throwable);
                this.renderThrowable(buffer, throwable, context, new HashSet<Throwable>(), lineSeparator);
            }
            catch (final Exception error) {
                if (error != ThrowableStackTraceRenderer.MAX_LINE_COUNT_EXCEEDED) {
                    throw error;
                }
            }
        }
    }
    
    C createContext(final Throwable throwable) {
        final Map<Throwable, Context.Metadata> metadataByThrowable = Context.Metadata.ofThrowable(throwable);
        return (C)new Context(0, metadataByThrowable);
    }
    
    void renderThrowable(final StringBuilder buffer, final Throwable throwable, final C context, final Set<Throwable> visitedThrowables, final String lineSeparator) {
        this.renderThrowable(buffer, throwable, context, visitedThrowables, "", lineSeparator, "");
    }
    
    private void renderThrowable(final StringBuilder buffer, final Throwable throwable, final C context, final Set<Throwable> visitedThrowables, final String prefix, final String lineSeparator, final String caption) {
        this.acquireLineCapacity(context);
        final boolean circular = !visitedThrowables.add(throwable);
        buffer.append(prefix);
        buffer.append(caption);
        if (circular) {
            buffer.append("[CIRCULAR REFERENCE: ");
            renderThrowableMessage(buffer, throwable);
            buffer.append(']');
            buffer.append(lineSeparator);
        }
        else {
            renderThrowableMessage(buffer, throwable);
            buffer.append(lineSeparator);
            this.renderStackTraceElements(buffer, throwable, context, prefix, lineSeparator);
            this.renderSuppressed(buffer, throwable.getSuppressed(), context, visitedThrowables, prefix + '\t', lineSeparator);
            this.renderCause(buffer, throwable.getCause(), context, visitedThrowables, prefix, lineSeparator);
        }
    }
    
    void acquireLineCapacity(final C context) {
        if (context.lineCount < this.maxLineCount) {
            ++context.lineCount;
            return;
        }
        throw ThrowableStackTraceRenderer.MAX_LINE_COUNT_EXCEEDED;
    }
    
    void renderSuppressed(final StringBuilder buffer, final Throwable[] suppressedThrowables, final C context, final Set<Throwable> visitedThrowables, final String prefix, final String lineSeparator) {
        for (final Throwable suppressedThrowable : suppressedThrowables) {
            this.renderThrowable(buffer, suppressedThrowable, context, visitedThrowables, prefix, lineSeparator, "Suppressed: ");
        }
    }
    
    private void renderCause(final StringBuilder buffer, final Throwable cause, final C context, final Set<Throwable> visitedThrowables, final String prefix, final String lineSeparator) {
        if (cause != null) {
            this.renderThrowable(buffer, cause, context, visitedThrowables, prefix, lineSeparator, "Caused by: ");
        }
    }
    
    static void renderThrowableMessage(final StringBuilder buffer, final Throwable throwable) {
        final String message = throwable.getLocalizedMessage();
        buffer.append(throwable.getClass().getName());
        if (message != null) {
            buffer.append(": ");
            buffer.append(message);
        }
    }
    
    final void renderStackTraceElements(final StringBuilder buffer, final Throwable throwable, final C context, final String prefix, final String lineSeparator) {
        context.ignoredStackTraceElementCount = 0;
        final Context.Metadata metadata = context.metadataByThrowable.get(throwable);
        final StackTraceElement[] stackTraceElements = throwable.getStackTrace();
        for (int i = 0; i < metadata.stackLength; ++i) {
            this.renderStackTraceElement(buffer, stackTraceElements[i], context, prefix, lineSeparator);
        }
        if (context.ignoredStackTraceElementCount > 0) {
            this.renderSuppressedCount(buffer, context, prefix, lineSeparator);
        }
        if (metadata.commonElementCount != 0) {
            this.acquireLineCapacity(context);
            buffer.append(prefix);
            buffer.append("\t... ");
            buffer.append(metadata.commonElementCount);
            buffer.append(" more");
            buffer.append(lineSeparator);
        }
    }
    
    void renderStackTraceElement(final StringBuilder buffer, final StackTraceElement stackTraceElement, final C context, final String prefix, final String lineSeparator) {
        final boolean stackTraceElementIgnored = this.isStackTraceElementIgnored(stackTraceElement);
        if (stackTraceElementIgnored) {
            ++context.ignoredStackTraceElementCount;
            return;
        }
        if (context.ignoredStackTraceElementCount > 0) {
            this.renderSuppressedCount(buffer, context, prefix, lineSeparator);
            context.ignoredStackTraceElementCount = 0;
        }
        this.acquireLineCapacity(context);
        buffer.append(prefix);
        buffer.append("\tat ");
        buffer.append(stackTraceElement);
        buffer.append(lineSeparator);
    }
    
    boolean isStackTraceElementIgnored(final StackTraceElement element) {
        if (this.ignoredPackageNames != null) {
            final String className = element.getClassName();
            for (final String ignoredPackageName : this.ignoredPackageNames) {
                if (className.startsWith(ignoredPackageName)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    void renderSuppressedCount(final StringBuilder buffer, final C context, final String prefix, final String lineSeparator) {
        this.acquireLineCapacity(context);
        buffer.append(prefix);
        if (context.ignoredStackTraceElementCount == 1) {
            buffer.append("\t...");
        }
        else {
            buffer.append("\t... suppressed ");
            buffer.append(context.ignoredStackTraceElementCount);
            buffer.append(" lines");
        }
        buffer.append(lineSeparator);
    }
    
    static {
        MAX_LINE_COUNT_EXCEEDED = new RuntimeException("max-line-count-exceeded");
    }
    
    static class Context
    {
        int lineCount;
        int ignoredStackTraceElementCount;
        final Map<Throwable, Metadata> metadataByThrowable;
        
        Context(final int ignoredStackTraceElementCount, final Map<Throwable, Metadata> metadataByThrowable) {
            this.lineCount = 0;
            this.ignoredStackTraceElementCount = ignoredStackTraceElementCount;
            this.metadataByThrowable = metadataByThrowable;
        }
        
        static final class Metadata
        {
            final int commonElementCount;
            final int stackLength;
            
            private Metadata(final int commonElementCount, final int stackLength) {
                this.commonElementCount = commonElementCount;
                this.stackLength = stackLength;
            }
            
            static Map<Throwable, Metadata> ofThrowable(final Throwable throwable) {
                final Map<Throwable, Metadata> metadataByThrowable = new HashMap<Throwable, Metadata>();
                populateMetadata(metadataByThrowable, new HashSet<Throwable>(), null, throwable);
                return metadataByThrowable;
            }
            
            private static void populateMetadata(final Map<Throwable, Metadata> metadataByThrowable, final Set<Throwable> visitedThrowables, final Throwable parentThrowable, final Throwable throwable) {
                final StackTraceElement[] rootTrace = (StackTraceElement[])((parentThrowable == null) ? null : parentThrowable.getStackTrace());
                final Metadata metadata = populateMetadata(rootTrace, throwable.getStackTrace());
                metadataByThrowable.put(throwable, metadata);
                for (final Throwable suppressed : throwable.getSuppressed()) {
                    if (!visitedThrowables.contains(suppressed)) {
                        visitedThrowables.add(suppressed);
                        populateMetadata(metadataByThrowable, visitedThrowables, throwable, suppressed);
                    }
                }
                final Throwable cause = throwable.getCause();
                if (cause != null && !visitedThrowables.contains(cause)) {
                    visitedThrowables.add(cause);
                    populateMetadata(metadataByThrowable, visitedThrowables, throwable, cause);
                }
            }
            
            private static Metadata populateMetadata(final StackTraceElement[] parentTrace, final StackTraceElement[] currentTrace) {
                int commonElementCount;
                int stackLength;
                if (parentTrace != null) {
                    int parentIndex;
                    int currentIndex;
                    for (parentIndex = parentTrace.length - 1, currentIndex = currentTrace.length - 1; parentIndex >= 0 && currentIndex >= 0 && parentTrace[parentIndex].equals(currentTrace[currentIndex]); --parentIndex, --currentIndex) {}
                    commonElementCount = currentTrace.length - 1 - currentIndex;
                    stackLength = currentIndex + 1;
                }
                else {
                    commonElementCount = 0;
                    stackLength = currentTrace.length;
                }
                return new Metadata(commonElementCount, stackLength);
            }
        }
    }
}
