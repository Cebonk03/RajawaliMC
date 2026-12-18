// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import java.util.Iterator;
import com.google.errorprone.annotations.InlineMe;
import com.google.errorprone.annotations.CheckReturnValue;
import com.google.errorprone.annotations.ForOverride;
import com.google.j2objc.annotations.RetainedWith;
import com.google.errorprone.annotations.concurrent.LazyInit;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public abstract class Converter<A, B> implements Function<A, B>
{
    private final boolean handleNullAutomatically;
    @LazyInit
    @RetainedWith
    private transient Converter<B, A> reverse;
    
    protected Converter() {
        this(true);
    }
    
    Converter(final boolean handleNullAutomatically) {
        this.handleNullAutomatically = handleNullAutomatically;
    }
    
    @ForOverride
    protected abstract B doForward(final A a);
    
    @ForOverride
    protected abstract A doBackward(final B b);
    
    public final B convert(final A a) {
        return this.correctedDoForward(a);
    }
    
    B correctedDoForward(final A a) {
        if (this.handleNullAutomatically) {
            return (a == null) ? null : Preconditions.checkNotNull(this.doForward(a));
        }
        return this.unsafeDoForward(a);
    }
    
    A correctedDoBackward(final B b) {
        if (this.handleNullAutomatically) {
            return (b == null) ? null : Preconditions.checkNotNull(this.doBackward(b));
        }
        return this.unsafeDoBackward(b);
    }
    
    private B unsafeDoForward(final A a) {
        return this.doForward(NullnessCasts.uncheckedCastNullableTToT(a));
    }
    
    private A unsafeDoBackward(final B b) {
        return this.doBackward(NullnessCasts.uncheckedCastNullableTToT(b));
    }
    
    public Iterable<B> convertAll(final Iterable<? extends A> fromIterable) {
        Preconditions.checkNotNull(fromIterable, (Object)"fromIterable");
        return () -> new Converter.Converter$1(this, fromIterable);
    }
    
    @CheckReturnValue
    public Converter<B, A> reverse() {
        final Converter<B, A> result = this.reverse;
        return (result == null) ? (this.reverse = (Converter<B, A>)new Converter.ReverseConverter(this)) : result;
    }
    
    public final <C> Converter<A, C> andThen(final Converter<B, C> secondConverter) {
        return (Converter<A, C>)this.doAndThen((Converter<B, Object>)secondConverter);
    }
    
     <C> Converter<A, C> doAndThen(final Converter<B, C> secondConverter) {
        return (Converter<A, C>)new Converter.ConverterComposition(this, (Converter)Preconditions.checkNotNull(secondConverter));
    }
    
    @Deprecated
    @InlineMe(replacement = "this.convert(a)")
    @Override
    public final B apply(final A a) {
        return this.convert(a);
    }
    
    @Override
    public boolean equals(final Object object) {
        return super.equals(object);
    }
    
    public static <A, B> Converter<A, B> from(final Function<? super A, ? extends B> forwardFunction, final Function<? super B, ? extends A> backwardFunction) {
        return (Converter<A, B>)new Converter.FunctionBasedConverter((Function)forwardFunction, (Function)backwardFunction, (Converter.Converter$1)null);
    }
    
    public static <T> Converter<T, T> identity() {
        return Converter.IdentityConverter.INSTANCE;
    }
}
