// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import java.util.Queue;
import java.util.Set;
import java.util.Deque;
import java.util.Collection;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import org.apache.logging.log4j.util.StackLocatorUtil;
import java.util.Map;
import org.apache.logging.log4j.util.LoaderUtil;
import java.util.List;

final class ThrowableExtendedStackTraceRenderer extends ThrowableStackTraceRenderer<ExtendedContext>
{
    private static final ClassLoadingStrategy[] CLASS_LOADING_STRATEGIES;
    
    ThrowableExtendedStackTraceRenderer(final List<String> ignoredPackageNames, final int maxLineCount) {
        super(ignoredPackageNames, maxLineCount);
    }
    
    @Override
    ExtendedContext createContext(final Throwable throwable) {
        return ofThrowable(throwable);
    }
    
    @Override
    void renderStackTraceElement(final StringBuilder buffer, final StackTraceElement stackTraceElement, final ExtendedContext context, final String prefix, final String lineSeparator) {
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
        final ClassResourceInfo classResourceInfo = context.classResourceInfoByName.get(stackTraceElement.getClassName());
        if (classResourceInfo != null) {
            buffer.append(' ');
            classResourceInfo.render(buffer);
        }
        buffer.append(lineSeparator);
    }
    
    static {
        CLASS_LOADING_STRATEGIES = new ClassLoadingStrategy[] { (loader, className) -> (loader != null) ? loader.loadClass(className) : null, (loader, className) -> LoaderUtil.loadClass(className), (loader, className) -> ThrowableExtendedStackTraceRenderer.class.getClassLoader().loadClass(className) };
    }
    
    static final class ExtendedContext extends Context
    {
        private final Map<String, ClassResourceInfo> classResourceInfoByName;
        
        private ExtendedContext(final int ignoredStackTraceElementCount, final Map<Throwable, Metadata> metadataByThrowable, final Map<String, ClassResourceInfo> classResourceInfoByName) {
            super(ignoredStackTraceElementCount, metadataByThrowable);
            this.classResourceInfoByName = classResourceInfoByName;
        }
        
        private static ExtendedContext ofThrowable(final Throwable throwable) {
            final Map<Throwable, Metadata> metadataByThrowable = Metadata.ofThrowable(throwable);
            final Map<String, ClassResourceInfo> classResourceInfoByName = createClassResourceInfoByName(throwable, metadataByThrowable);
            return new ExtendedContext(0, metadataByThrowable, classResourceInfoByName);
        }
        
        private static Map<String, ClassResourceInfo> createClassResourceInfoByName(final Throwable rootThrowable, final Map<Throwable, Metadata> metadataByThrowable) {
            final Deque<Class<?>> executionStackTrace = StackLocatorUtil.getCurrentStackTrace();
            final Map<String, ClassResourceInfo> classResourceInfoByName = new HashMap<String, ClassResourceInfo>();
            final Set<Throwable> visitedThrowables = new HashSet<Throwable>();
            final Queue<Throwable> pendingThrowables = new ArrayDeque<Throwable>(Collections.singleton(rootThrowable));
            Throwable throwable;
            while ((throwable = pendingThrowables.poll()) != null && visitedThrowables.add(throwable)) {
                final Throwable cause = throwable.getCause();
                if (cause != null) {
                    pendingThrowables.offer(cause);
                }
                final Metadata metadata = metadataByThrowable.get(throwable);
                if (metadata == null) {
                    continue;
                }
                Class<?> executionStackTraceElementClass = executionStackTrace.isEmpty() ? null : executionStackTrace.peekLast();
                ClassLoader lastLoader = null;
                final StackTraceElement[] stackTraceElements = throwable.getStackTrace();
                for (int throwableStackIndex = metadata.stackLength - 1; throwableStackIndex >= 0; --throwableStackIndex) {
                    final StackTraceElement throwableStackTraceElement = stackTraceElements[throwableStackIndex];
                    final String throwableStackTraceElementClassName = throwableStackTraceElement.getClassName();
                    ClassResourceInfo classResourceInfo = classResourceInfoByName.get(throwableStackTraceElementClassName);
                    if (classResourceInfo != null) {
                        if (classResourceInfo.clazz != null) {
                            lastLoader = classResourceInfo.clazz.getClassLoader();
                        }
                    }
                    else if (executionStackTraceElementClass != null && throwableStackTraceElementClassName.equals(executionStackTraceElementClass.getName())) {
                        classResourceInfo = new ClassResourceInfo(executionStackTraceElementClass, true);
                        classResourceInfoByName.put(throwableStackTraceElementClassName, classResourceInfo);
                        lastLoader = classResourceInfo.clazz.getClassLoader();
                        executionStackTrace.pollLast();
                        executionStackTraceElementClass = executionStackTrace.peekLast();
                    }
                    else {
                        final Class<?> stackTraceElementClass = loadClass(lastLoader, throwableStackTraceElementClassName);
                        classResourceInfo = ((stackTraceElementClass != null) ? new ClassResourceInfo(stackTraceElementClass, false) : ClassResourceInfo.UNKNOWN);
                        classResourceInfoByName.put(throwableStackTraceElementClassName, classResourceInfo);
                    }
                }
            }
            return classResourceInfoByName;
        }
        
        private static Class<?> loadClass(final ClassLoader loader, final String className) {
            for (final ClassLoadingStrategy strategy : ThrowableExtendedStackTraceRenderer.CLASS_LOADING_STRATEGIES) {
                try {
                    final Class<?> clazz = strategy.run(loader, className);
                    if (clazz != null) {
                        return clazz;
                    }
                }
                catch (final Exception ex) {}
            }
            return null;
        }
    }
    
    private interface ClassLoadingStrategy
    {
        Class<?> run(final ClassLoader loader, final String className) throws Exception;
    }
}
