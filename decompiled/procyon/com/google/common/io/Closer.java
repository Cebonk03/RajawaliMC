// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.io;

import java.util.logging.Level;
import com.google.common.base.Throwables;
import java.io.IOException;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.base.Preconditions;
import java.util.ArrayDeque;
import java.util.Deque;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import java.io.Closeable;

@J2ktIncompatible
@GwtIncompatible
public final class Closer implements Closeable
{
    @VisibleForTesting
    final Suppressor suppressor;
    private final Deque<Closeable> stack;
    private Throwable thrown;
    private static final Suppressor SUPPRESSING_SUPPRESSOR;
    
    public static Closer create() {
        return new Closer(Closer.SUPPRESSING_SUPPRESSOR);
    }
    
    @VisibleForTesting
    Closer(final Suppressor suppressor) {
        this.stack = new ArrayDeque<Closeable>(4);
        this.suppressor = Preconditions.checkNotNull(suppressor);
    }
    
    @CanIgnoreReturnValue
    @ParametricNullness
    public <C extends Closeable> C register(@ParametricNullness final C closeable) {
        if (closeable != null) {
            this.stack.addFirst(closeable);
        }
        return closeable;
    }
    
    public RuntimeException rethrow(final Throwable e) throws IOException {
        Preconditions.checkNotNull(e);
        Throwables.throwIfInstanceOf(this.thrown = e, (Class)IOException.class);
        Throwables.throwIfUnchecked(e);
        throw new RuntimeException(e);
    }
    
    public <X extends Exception> RuntimeException rethrow(final Throwable e, final Class<X> declaredType) throws IOException, X, Exception {
        Preconditions.checkNotNull(e);
        Throwables.throwIfInstanceOf(this.thrown = e, (Class)IOException.class);
        Throwables.throwIfInstanceOf(e, (Class)declaredType);
        Throwables.throwIfUnchecked(e);
        throw new RuntimeException(e);
    }
    
    public <X1 extends Exception, X2 extends Exception> RuntimeException rethrow(final Throwable e, final Class<X1> declaredType1, final Class<X2> declaredType2) throws IOException, X1, X2, Exception {
        Preconditions.checkNotNull(e);
        Throwables.throwIfInstanceOf(this.thrown = e, (Class)IOException.class);
        Throwables.throwIfInstanceOf(e, (Class)declaredType1);
        Throwables.throwIfInstanceOf(e, (Class)declaredType2);
        Throwables.throwIfUnchecked(e);
        throw new RuntimeException(e);
    }
    
    @Override
    public void close() throws IOException {
        Throwable throwable = this.thrown;
        while (!this.stack.isEmpty()) {
            final Closeable closeable = this.stack.removeFirst();
            try {
                closeable.close();
            }
            catch (final Throwable e) {
                if (throwable == null) {
                    throwable = e;
                }
                else {
                    this.suppressor.suppress(closeable, throwable, e);
                }
            }
        }
        if (this.thrown == null && throwable != null) {
            Throwables.throwIfInstanceOf(throwable, (Class)IOException.class);
            Throwables.throwIfUnchecked(throwable);
            throw new AssertionError((Object)throwable);
        }
    }
    
    static {
        SUPPRESSING_SUPPRESSOR = ((closeable, thrown, suppressed) -> {
            if (thrown != suppressed) {
                try {
                    thrown.addSuppressed(suppressed);
                }
                catch (final Throwable e) {
                    Closeables.logger.log(Level.WARNING, "Suppressing exception thrown when closing " + closeable, suppressed);
                }
            }
        });
    }
    
    @VisibleForTesting
    interface Suppressor
    {
        void suppress(final Closeable closeable, final Throwable thrown, final Throwable suppressed);
    }
}
