// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.stream.Stream;
import java.util.function.Supplier;
import java.util.function.Consumer;
import com.mojang.serialization.codecs.FieldDecoder;
import java.util.function.Function;
import com.mojang.datafixers.util.Pair;

public interface Decoder<A>
{
     <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> p0, final T p1);
    
    default <T> DataResult<A> parse(final DynamicOps<T> ops, final T input) {
        return this.decode((DynamicOps<Object>)ops, input).map((Function<? super Pair<A, Object>, ? extends A>)Pair::getFirst);
    }
    
    default <T> DataResult<Pair<A, T>> decode(final Dynamic<T> input) {
        return this.decode(input.getOps(), input.getValue());
    }
    
    default <T> DataResult<A> parse(final Dynamic<T> input) {
        return this.decode((Dynamic<Object>)input).map((Function<? super Pair<A, Object>, ? extends A>)Pair::getFirst);
    }
    
    default Terminal<A> terminal() {
        return this::parse;
    }
    
    default Decoder.Boxed<A> boxed() {
        return (Decoder.Boxed<A>)this::decode;
    }
    
    default Decoder.Simple<A> simple() {
        return (Decoder.Simple<A>)this::parse;
    }
    
    default MapDecoder<A> fieldOf(final String name) {
        return new FieldDecoder<A>(name, this);
    }
    
    default <B> Decoder<B> flatMap(final Function<? super A, ? extends DataResult<? extends B>> function) {
        return new Decoder<B>() {
            @Override
            public <T> DataResult<Pair<B, T>> decode(final DynamicOps<T> ops, final T input) {
                return Decoder.this.decode(ops, input).flatMap(p -> {
                    final Object val$function = function;
                    return function.apply(p.getFirst()).map(r -> Pair.of(r, p.getSecond()));
                });
            }
            
            @Override
            public String toString() {
                return Decoder.this.toString() + "[flatMapped]";
            }
        };
    }
    
    default <B> Decoder<B> map(final Function<? super A, ? extends B> function) {
        return new Decoder<B>() {
            @Override
            public <T> DataResult<Pair<B, T>> decode(final DynamicOps<T> ops, final T input) {
                return Decoder.this.decode(ops, input).map(p -> {
                    final Object val$function = function;
                    return p.mapFirst(function);
                });
            }
            
            @Override
            public String toString() {
                return Decoder.this.toString() + "[mapped]";
            }
        };
    }
    
    default Decoder<A> promotePartial(final Consumer<String> onError) {
        return new Decoder<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T input) {
                return Decoder.this.decode(ops, input).promotePartial(onError);
            }
            
            @Override
            public String toString() {
                return Decoder.this.toString() + "[promotePartial]";
            }
        };
    }
    
    default Decoder<A> withLifecycle(final Lifecycle lifecycle) {
        return (Decoder<A>)new Decoder.Decoder$4(this, lifecycle);
    }
    
    default <A> Decoder<A> ofTerminal(final Terminal<? extends A> terminal) {
        return terminal.decoder().map((Function<? super A, ? extends A>)Function.identity());
    }
    
    default <A> Decoder<A> ofBoxed(final Decoder.Boxed<? extends A> boxed) {
        return boxed.decoder().map(Function.identity());
    }
    
    default <A> Decoder<A> ofSimple(final Decoder.Simple<? extends A> simple) {
        return simple.decoder().map(Function.identity());
    }
    
    default <A> MapDecoder<A> unit(final A instance) {
        return unit(() -> instance);
    }
    
    default <A> MapDecoder<A> unit(final Supplier<A> instance) {
        return new MapDecoder.Implementation<A>() {
            @Override
            public <T> DataResult<A> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                return DataResult.success(instance.get());
            }
            
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return Stream.empty();
            }
            
            @Override
            public String toString() {
                return "UnitDecoder[" + String.valueOf(instance.get());
            }
        };
    }
    
    default <A> Decoder<A> error(final String error) {
        return (Decoder<A>)new Decoder.Decoder$6(error);
    }
    
    public interface Terminal<A>
    {
         <T> DataResult<A> decode(final DynamicOps<T> p0, final T p1);
        
        default Decoder<A> decoder() {
            return (Decoder<A>)new Terminal.Decoder$Terminal$1(this);
        }
    }
}
