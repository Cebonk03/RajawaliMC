// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types;

import com.mojang.serialization.Decoder;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.function.Function;

public final class Func<A, B> extends Type<Function<A, B>>
{
    protected final Type<A> first;
    protected final Type<B> second;
    
    public Func(final Type<A> first, final Type<B> second) {
        this.first = first;
        this.second = second;
    }
    
    @Override
    public TypeTemplate buildTemplate() {
        throw new UnsupportedOperationException("No template for function types.");
    }
    
    @Override
    protected Codec<Function<A, B>> buildCodec() {
        return Codec.of(Encoder.error("Cannot save a function"), Decoder.error("Cannot read a function"));
    }
    
    @Override
    public String toString() {
        return "(" + String.valueOf(this.first) + " -> " + String.valueOf(this.second);
    }
    
    @Override
    public boolean equals(final Object obj, final boolean ignoreRecursionPoints, final boolean checkIndex) {
        if (!(obj instanceof Func)) {
            return false;
        }
        final Func<?, ?> that = (Func<?, ?>)obj;
        return this.first.equals(that.first, ignoreRecursionPoints, checkIndex) && this.second.equals(that.second, ignoreRecursionPoints, checkIndex);
    }
    
    @Override
    public int hashCode() {
        int result = this.first.hashCode();
        result = 31 * result + this.second.hashCode();
        return result;
    }
    
    public Type<A> first() {
        return this.first;
    }
    
    public Type<B> second() {
        return this.second;
    }
}
