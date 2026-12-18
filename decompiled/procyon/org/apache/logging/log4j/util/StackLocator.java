// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import java.util.stream.Stream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public final class StackLocator
{
    private static final StackWalker WALKER;
    private static final StackWalker STACK_WALKER;
    private static final StackLocator INSTANCE;
    
    public static StackLocator getInstance() {
        return StackLocator.INSTANCE;
    }
    
    private StackLocator() {
    }
    
    public Class<?> getCallerClass(final Class<?> sentinelClass, final Predicate<Class<?>> callerPredicate) {
        if (sentinelClass == null) {
            throw new IllegalArgumentException("sentinelClass cannot be null");
        }
        if (callerPredicate == null) {
            throw new IllegalArgumentException("callerPredicate cannot be null");
        }
        return StackLocator.WALKER.walk(s -> s.map(StackWalker.StackFrame::getDeclaringClass).dropWhile(clazz -> !sentinelClass.equals(clazz)).dropWhile(clazz -> sentinelClass.equals(clazz) || !callerPredicate.test(clazz)).findFirst().orElse(null));
    }
    
    public Class<?> getCallerClass(final String fqcn, final String pkg) {
        return StackLocator.WALKER.walk(s -> s.dropWhile(f -> !f.getClassName().equals(fqcn)).dropWhile(f -> f.getClassName().equals(fqcn)).dropWhile(f -> !f.getClassName().startsWith(pkg)).findFirst()).map((Function<? super Object, ? extends Class<?>>)StackWalker.StackFrame::getDeclaringClass).orElse(null);
    }
    
    public Class<?> getCallerClass(final Class<?> anchor) {
        return StackLocator.WALKER.walk(s -> s.dropWhile(f -> !f.getDeclaringClass().equals(anchor)).dropWhile(f -> f.getDeclaringClass().equals(anchor)).findFirst()).map((Function<? super Object, ? extends Class<?>>)StackWalker.StackFrame::getDeclaringClass).orElse(null);
    }
    
    public Class<?> getCallerClass(final int depth) {
        return StackLocator.WALKER.walk(s -> s.skip(depth).findFirst()).map((Function<? super Object, ? extends Class<?>>)StackWalker.StackFrame::getDeclaringClass).orElse(null);
    }
    
    public Deque<Class<?>> getCurrentStackTrace() {
        if (PrivateSecurityManagerStackTraceUtil.isEnabled()) {
            return PrivateSecurityManagerStackTraceUtil.getCurrentStackTrace();
        }
        final Deque<Class<?>> stack = new ArrayDeque<Class<?>>();
        return StackLocator.WALKER.walk(s -> {
            s.forEach(f -> stack.add(f.getDeclaringClass()));
            return stack;
        });
    }
    
    public StackTraceElement calcLocation(final String fqcnOfLogger) {
        return StackLocator.STACK_WALKER.walk(s -> s.dropWhile(f -> !f.getClassName().equals(fqcnOfLogger)).dropWhile(f -> f.getClassName().equals(fqcnOfLogger)).findFirst()).map((Function<? super Object, ? extends StackTraceElement>)StackWalker.StackFrame::toStackTraceElement).orElse(null);
    }
    
    public StackTraceElement getStackTraceElement(final int depth) {
        return StackLocator.STACK_WALKER.walk(s -> s.skip(depth).findFirst()).map((Function<? super Object, ? extends StackTraceElement>)StackWalker.StackFrame::toStackTraceElement).orElse(null);
    }
    
    static {
        WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
        STACK_WALKER = StackWalker.getInstance();
        INSTANCE = new StackLocator();
    }
}
