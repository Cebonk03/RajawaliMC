// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function3;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import java.util.stream.Stream;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import java.util.function.Function;
import com.mojang.datafixers.kinds.App;

public final class RecordCodecBuilder<O, F> implements App<RecordCodecBuilder.Mu<O>, F>
{
    private final Function<O, F> getter;
    private final Function<O, MapEncoder<F>> encoder;
    private final MapDecoder<F> decoder;
    
    public static <O, F> RecordCodecBuilder<O, F> unbox(final App<RecordCodecBuilder.Mu<O>, F> box) {
        return (RecordCodecBuilder)box;
    }
    
    private RecordCodecBuilder(final Function<O, F> getter, final Function<O, MapEncoder<F>> encoder, final MapDecoder<F> decoder) {
        this.getter = getter;
        this.encoder = encoder;
        this.decoder = decoder;
    }
    
    public static <O> Instance<O> instance() {
        return new Instance<O>();
    }
    
    public static <O, F> RecordCodecBuilder<O, F> of(final Function<O, F> getter, final String name, final Codec<F> fieldCodec) {
        return of(getter, fieldCodec.fieldOf(name));
    }
    
    public static <O, F> RecordCodecBuilder<O, F> of(final Function<O, F> getter, final MapCodec<F> codec) {
        return new RecordCodecBuilder<O, F>(getter, o -> codec, (MapDecoder<F>)codec);
    }
    
    public static <O, F> RecordCodecBuilder<O, F> point(final F instance) {
        return new RecordCodecBuilder<O, F>(o -> instance, o -> Encoder.empty(), Decoder.unit(instance));
    }
    
    public static <O, F> RecordCodecBuilder<O, F> stable(final F instance) {
        return point(instance, Lifecycle.stable());
    }
    
    public static <O, F> RecordCodecBuilder<O, F> deprecated(final F instance, final int since) {
        return point(instance, Lifecycle.deprecated(since));
    }
    
    public static <O, F> RecordCodecBuilder<O, F> point(final F instance, final Lifecycle lifecycle) {
        return new RecordCodecBuilder<O, F>(o -> instance, o -> Encoder.empty().withLifecycle(lifecycle), Decoder.unit(instance).withLifecycle(lifecycle));
    }
    
    public static <O> Codec<O> create(final Function<Instance<O>, ? extends App<RecordCodecBuilder.Mu<O>, O>> builder) {
        return build((App<RecordCodecBuilder.Mu<O>, O>)builder.apply(instance())).codec();
    }
    
    public static <O> MapCodec<O> mapCodec(final Function<Instance<O>, ? extends App<RecordCodecBuilder.Mu<O>, O>> builder) {
        return build((App<RecordCodecBuilder.Mu<O>, O>)builder.apply(instance()));
    }
    
    public <E> RecordCodecBuilder<O, E> dependent(final Function<O, E> getter, final MapEncoder<E> encoder, final Function<? super F, ? extends MapDecoder<E>> decoderGetter) {
        return new RecordCodecBuilder<O, E>(getter, o -> encoder, (MapDecoder<E>)new RecordCodecBuilder.RecordCodecBuilder$1(this, (Function)decoderGetter, (MapEncoder)encoder));
    }
    
    public static <O> MapCodec<O> build(final App<RecordCodecBuilder.Mu<O>, O> builderBox) {
        final RecordCodecBuilder<O, O> builder = unbox(builderBox);
        return new MapCodec<O>() {
            @Override
            public <T> DataResult<O> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                return (DataResult<O>)builder.decoder.decode(ops, input);
            }
            
            @Override
            public <T> RecordBuilder<T> encode(final O input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                return builder.encoder.apply((O)input).encode((Object)input, ops, prefix);
            }
            
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return builder.decoder.keys(ops);
            }
            
            @Override
            public String toString() {
                return "RecordCodec[" + String.valueOf(builder.decoder);
            }
        };
    }
    
    public static final class Instance<O> implements Applicative<RecordCodecBuilder.Mu<O>, Instance.Mu<O>>
    {
        public <A> App<RecordCodecBuilder.Mu<O>, A> stable(final A a) {
            return (App<RecordCodecBuilder.Mu<O>, A>)RecordCodecBuilder.stable(a);
        }
        
        public <A> App<RecordCodecBuilder.Mu<O>, A> deprecated(final A a, final int since) {
            return (App<RecordCodecBuilder.Mu<O>, A>)RecordCodecBuilder.deprecated(a, since);
        }
        
        public <A> App<RecordCodecBuilder.Mu<O>, A> point(final A a, final Lifecycle lifecycle) {
            return (App<RecordCodecBuilder.Mu<O>, A>)RecordCodecBuilder.point(a, lifecycle);
        }
        
        @Override
        public <A> App<RecordCodecBuilder.Mu<O>, A> point(final A a) {
            return (App<RecordCodecBuilder.Mu<O>, A>)RecordCodecBuilder.point(a);
        }
        
        @Override
        public <A, R> Function<App<RecordCodecBuilder.Mu<O>, A>, App<RecordCodecBuilder.Mu<O>, R>> lift1(final App<RecordCodecBuilder.Mu<O>, Function<A, R>> function) {
            return (Function<App<RecordCodecBuilder.Mu<O>, A>, App<RecordCodecBuilder.Mu<O>, R>>)(fa -> {
                final RecordCodecBuilder<O, Function<Object, Object>> f = RecordCodecBuilder.unbox((App<RecordCodecBuilder.Mu<O>, Function<Object, Object>>)function);
                final RecordCodecBuilder<O, Object> a = RecordCodecBuilder.unbox((App<RecordCodecBuilder.Mu<O>, Object>)fa);
                new RecordCodecBuilder(o -> ((Function)f.getter.apply((O)o)).apply(a.getter.apply((O)o)), o -> {
                    final MapEncoder<Function<Object, Object>> fEnc = (MapEncoder<Function<Object, Object>>)f.encoder.apply((O)o);
                    final MapEncoder<Object> aEnc = (MapEncoder<Object>)a.encoder.apply((O)o);
                    final Object aFromO = a.getter.apply((O)o);
                    return new MapEncoder.Implementation<R>() {
                        final /* synthetic */ MapEncoder val$fEnc;
                        final /* synthetic */ MapEncoder val$aEnc;
                        final /* synthetic */ Object val$aFromO;
                        
                        @Override
                        public <T> RecordBuilder<T> encode(final R input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                            this.val$fEnc.encode(a1 -> input, ops, prefix);
                            this.val$aEnc.encode(this.val$aFromO, ops, prefix);
                            return prefix;
                        }
                        
                        @Override
                        public <T> Stream<T> keys(final DynamicOps<T> ops) {
                            return Stream.concat((Stream<? extends T>)this.val$aEnc.keys(ops), (Stream<? extends T>)this.val$fEnc.keys(ops));
                        }
                        
                        @Override
                        public String toString() {
                            return String.valueOf(this.val$fEnc) + " * " + String.valueOf(this.val$aEnc);
                        }
                    };
                }, (MapDecoder<App<RecordCodecBuilder.Mu<O>, R>>)new MapDecoder.Implementation<R>() {
                    final /* synthetic */ RecordCodecBuilder val$a;
                    final /* synthetic */ RecordCodecBuilder val$f;
                    
                    @Override
                    public <T> DataResult<R> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                        return this.val$a.decoder.decode(ops, input).flatMap(ar -> {
                            final Object val$f = this.val$f;
                            return f.decoder.decode(ops, (MapLike<Object>)input).map(fr -> fr.apply(ar));
                        });
                    }
                    
                    @Override
                    public <T> Stream<T> keys(final DynamicOps<T> ops) {
                        return Stream.concat((Stream<? extends T>)this.val$a.decoder.keys((DynamicOps<? extends T>)ops), (Stream<? extends T>)this.val$f.decoder.keys((DynamicOps<? extends T>)ops));
                    }
                    
                    @Override
                    public String toString() {
                        return String.valueOf(this.val$f.decoder) + " * " + String.valueOf(this.val$a.decoder);
                    }
                });
                return;
            });
        }
        
        @Override
        public <A, B, R> App<RecordCodecBuilder.Mu<O>, R> ap2(final App<RecordCodecBuilder.Mu<O>, BiFunction<A, B, R>> func, final App<RecordCodecBuilder.Mu<O>, A> a, final App<RecordCodecBuilder.Mu<O>, B> b) {
            final RecordCodecBuilder<O, BiFunction<A, B, R>> function = RecordCodecBuilder.unbox(func);
            final RecordCodecBuilder<O, A> fa = RecordCodecBuilder.unbox(a);
            final RecordCodecBuilder<O, B> fb = RecordCodecBuilder.unbox(b);
            return new RecordCodecBuilder<O, R>(o -> ((BiFunction)function.getter.apply((O)o)).apply(fa.getter.apply((O)o), fb.getter.apply((O)o)), o -> {
                final MapEncoder<BiFunction<Object, Object, Object>> fEncoder = (MapEncoder<BiFunction<Object, Object, Object>>)function.encoder.apply((O)o);
                final MapEncoder<Object> aEncoder = (MapEncoder<Object>)fa.encoder.apply((O)o);
                final Object aFromO = fa.getter.apply((O)o);
                final MapEncoder<Object> bEncoder = (MapEncoder<Object>)fb.encoder.apply((O)o);
                final Object bFromO = fb.getter.apply((O)o);
                return new MapEncoder.Implementation<R>() {
                    final /* synthetic */ MapEncoder val$fEncoder;
                    final /* synthetic */ MapEncoder val$aEncoder;
                    final /* synthetic */ Object val$aFromO;
                    final /* synthetic */ MapEncoder val$bEncoder;
                    final /* synthetic */ Object val$bFromO;
                    
                    @Override
                    public <T> RecordBuilder<T> encode(final R input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                        this.val$fEncoder.encode((a1, b1) -> input, ops, prefix);
                        this.val$aEncoder.encode(this.val$aFromO, ops, prefix);
                        this.val$bEncoder.encode(this.val$bFromO, ops, prefix);
                        return prefix;
                    }
                    
                    @Override
                    public <T> Stream<T> keys(final DynamicOps<T> ops) {
                        return Stream.of((Stream[])new Stream[] { this.val$fEncoder.keys(ops), this.val$aEncoder.keys(ops), this.val$bEncoder.keys(ops) }).flatMap((Function<? super Stream, ? extends Stream<? extends T>>)Function.identity());
                    }
                    
                    @Override
                    public String toString() {
                        return String.valueOf(this.val$fEncoder) + " * " + String.valueOf(this.val$aEncoder) + " * " + String.valueOf(this.val$bEncoder);
                    }
                };
            }, (MapDecoder<R>)new MapDecoder.Implementation<R>() {
                @Override
                public <T> DataResult<R> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                    return DataResult.unbox((App<DataResult.Mu, R>)DataResult.instance().ap2((App<DataResult.Mu, BiFunction<Object, Object, R>>)function.decoder.decode(ops, input), (App<DataResult.Mu, Object>)fa.decoder.decode(ops, input), (App<DataResult.Mu, Object>)fb.decoder.decode(ops, input)));
                }
                
                @Override
                public <T> Stream<T> keys(final DynamicOps<T> ops) {
                    return Stream.of((Stream[])new Stream[] { function.decoder.keys(ops), fa.decoder.keys(ops), fb.decoder.keys(ops) }).flatMap((Function<? super Stream, ? extends Stream<? extends T>>)Function.identity());
                }
                
                @Override
                public String toString() {
                    return String.valueOf(function.decoder) + " * " + String.valueOf(fa.decoder) + " * " + String.valueOf(fb.decoder);
                }
            });
        }
        
        @Override
        public <T1, T2, T3, R> App<RecordCodecBuilder.Mu<O>, R> ap3(final App<RecordCodecBuilder.Mu<O>, Function3<T1, T2, T3, R>> func, final App<RecordCodecBuilder.Mu<O>, T1> t1, final App<RecordCodecBuilder.Mu<O>, T2> t2, final App<RecordCodecBuilder.Mu<O>, T3> t3) {
            final RecordCodecBuilder<O, Function3<T1, T2, T3, R>> function = RecordCodecBuilder.unbox(func);
            final RecordCodecBuilder<O, T1> f1 = RecordCodecBuilder.unbox(t1);
            final RecordCodecBuilder<O, T2> f2 = RecordCodecBuilder.unbox(t2);
            final RecordCodecBuilder<O, T3> f3 = RecordCodecBuilder.unbox(t3);
            return new RecordCodecBuilder<O, R>(o -> ((Function3)function.getter.apply((O)o)).apply(f1.getter.apply((O)o), f2.getter.apply((O)o), f3.getter.apply((O)o)), o -> {
                final MapEncoder<Function3<Object, Object, Object, Object>> fEncoder = (MapEncoder<Function3<Object, Object, Object, Object>>)function.encoder.apply((O)o);
                final MapEncoder<Object> e1 = (MapEncoder<Object>)f1.encoder.apply((O)o);
                final Object v1 = f1.getter.apply((O)o);
                final MapEncoder<Object> e2 = (MapEncoder<Object>)f2.encoder.apply((O)o);
                final Object v2 = f2.getter.apply((O)o);
                final MapEncoder<Object> e3 = (MapEncoder<Object>)f3.encoder.apply((O)o);
                final Object v3 = f3.getter.apply((O)o);
                return new MapEncoder.Implementation<R>() {
                    final /* synthetic */ MapEncoder val$fEncoder;
                    final /* synthetic */ MapEncoder val$e1;
                    final /* synthetic */ Object val$v1;
                    final /* synthetic */ MapEncoder val$e2;
                    final /* synthetic */ Object val$v2;
                    final /* synthetic */ MapEncoder val$e3;
                    final /* synthetic */ Object val$v3;
                    
                    @Override
                    public <T> RecordBuilder<T> encode(final R input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                        this.val$fEncoder.encode((t1, t2, t3) -> input, ops, prefix);
                        this.val$e1.encode(this.val$v1, ops, prefix);
                        this.val$e2.encode(this.val$v2, ops, prefix);
                        this.val$e3.encode(this.val$v3, ops, prefix);
                        return prefix;
                    }
                    
                    @Override
                    public <T> Stream<T> keys(final DynamicOps<T> ops) {
                        return Stream.of((Stream[])new Stream[] { this.val$fEncoder.keys(ops), this.val$e1.keys(ops), this.val$e2.keys(ops), this.val$e3.keys(ops) }).flatMap((Function<? super Stream, ? extends Stream<? extends T>>)Function.identity());
                    }
                    
                    @Override
                    public String toString() {
                        return String.valueOf(this.val$fEncoder) + " * " + String.valueOf(this.val$e1) + " * " + String.valueOf(this.val$e2) + " * " + String.valueOf(this.val$e3);
                    }
                };
            }, (MapDecoder<R>)new MapDecoder.Implementation<R>() {
                @Override
                public <T> DataResult<R> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                    return DataResult.unbox((App<DataResult.Mu, R>)DataResult.instance().ap3((App<DataResult.Mu, Function3<Object, Object, Object, R>>)function.decoder.decode(ops, input), (App<DataResult.Mu, Object>)f1.decoder.decode(ops, input), (App<DataResult.Mu, Object>)f2.decoder.decode(ops, input), (App<DataResult.Mu, Object>)f3.decoder.decode(ops, input)));
                }
                
                @Override
                public <T> Stream<T> keys(final DynamicOps<T> ops) {
                    return Stream.of((Stream[])new Stream[] { function.decoder.keys(ops), f1.decoder.keys(ops), f2.decoder.keys(ops), f3.decoder.keys(ops) }).flatMap((Function<? super Stream, ? extends Stream<? extends T>>)Function.identity());
                }
                
                @Override
                public String toString() {
                    return String.valueOf(function.decoder) + " * " + String.valueOf(f1.decoder) + " * " + String.valueOf(f2.decoder) + " * " + String.valueOf(f3.decoder);
                }
            });
        }
        
        @Override
        public <T1, T2, T3, T4, R> App<RecordCodecBuilder.Mu<O>, R> ap4(final App<RecordCodecBuilder.Mu<O>, Function4<T1, T2, T3, T4, R>> func, final App<RecordCodecBuilder.Mu<O>, T1> t1, final App<RecordCodecBuilder.Mu<O>, T2> t2, final App<RecordCodecBuilder.Mu<O>, T3> t3, final App<RecordCodecBuilder.Mu<O>, T4> t4) {
            final RecordCodecBuilder<O, Function4<T1, T2, T3, T4, R>> function = RecordCodecBuilder.unbox(func);
            final RecordCodecBuilder<O, T1> f1 = RecordCodecBuilder.unbox(t1);
            final RecordCodecBuilder<O, T2> f2 = RecordCodecBuilder.unbox(t2);
            final RecordCodecBuilder<O, T3> f3 = RecordCodecBuilder.unbox(t3);
            final RecordCodecBuilder<O, T4> f4 = RecordCodecBuilder.unbox(t4);
            return new RecordCodecBuilder<O, R>(o -> ((Function4)function.getter.apply((O)o)).apply(f1.getter.apply((O)o), f2.getter.apply((O)o), f3.getter.apply((O)o), f4.getter.apply((O)o)), o -> {
                final MapEncoder<Function4<Object, Object, Object, Object, Object>> fEncoder = (MapEncoder<Function4<Object, Object, Object, Object, Object>>)function.encoder.apply((O)o);
                final MapEncoder<Object> e1 = (MapEncoder<Object>)f1.encoder.apply((O)o);
                final Object v1 = f1.getter.apply((O)o);
                final MapEncoder<Object> e2 = (MapEncoder<Object>)f2.encoder.apply((O)o);
                final Object v2 = f2.getter.apply((O)o);
                final MapEncoder<Object> e3 = (MapEncoder<Object>)f3.encoder.apply((O)o);
                final Object v3 = f3.getter.apply((O)o);
                final MapEncoder<Object> e4 = (MapEncoder<Object>)f4.encoder.apply((O)o);
                final Object v4 = f4.getter.apply((O)o);
                return new MapEncoder.Implementation<R>() {
                    final /* synthetic */ MapEncoder val$fEncoder;
                    final /* synthetic */ MapEncoder val$e1;
                    final /* synthetic */ Object val$v1;
                    final /* synthetic */ MapEncoder val$e2;
                    final /* synthetic */ Object val$v2;
                    final /* synthetic */ MapEncoder val$e3;
                    final /* synthetic */ Object val$v3;
                    final /* synthetic */ MapEncoder val$e4;
                    final /* synthetic */ Object val$v4;
                    
                    @Override
                    public <T> RecordBuilder<T> encode(final R input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                        this.val$fEncoder.encode((t1, t2, t3, t4) -> input, ops, prefix);
                        this.val$e1.encode(this.val$v1, ops, prefix);
                        this.val$e2.encode(this.val$v2, ops, prefix);
                        this.val$e3.encode(this.val$v3, ops, prefix);
                        this.val$e4.encode(this.val$v4, ops, prefix);
                        return prefix;
                    }
                    
                    @Override
                    public <T> Stream<T> keys(final DynamicOps<T> ops) {
                        return Stream.of((Stream[])new Stream[] { this.val$fEncoder.keys(ops), this.val$e1.keys(ops), this.val$e2.keys(ops), this.val$e3.keys(ops), this.val$e4.keys(ops) }).flatMap((Function<? super Stream, ? extends Stream<? extends T>>)Function.identity());
                    }
                    
                    @Override
                    public String toString() {
                        return String.valueOf(this.val$fEncoder) + " * " + String.valueOf(this.val$e1) + " * " + String.valueOf(this.val$e2) + " * " + String.valueOf(this.val$e3) + " * " + String.valueOf(this.val$e4);
                    }
                };
            }, (MapDecoder<R>)new MapDecoder.Implementation<R>() {
                @Override
                public <T> DataResult<R> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                    return DataResult.unbox((App<DataResult.Mu, R>)((Applicative<DataResult.Mu, Mu>)DataResult.instance()).ap4((App<DataResult.Mu, Function4<Object, Object, Object, Object, R>>)function.decoder.decode(ops, input), (App<DataResult.Mu, Object>)f1.decoder.decode(ops, input), (App<DataResult.Mu, Object>)f2.decoder.decode(ops, input), (App<DataResult.Mu, Object>)f3.decoder.decode(ops, input), (App<DataResult.Mu, Object>)f4.decoder.decode(ops, input)));
                }
                
                @Override
                public <T> Stream<T> keys(final DynamicOps<T> ops) {
                    return Stream.of((Stream[])new Stream[] { function.decoder.keys(ops), f1.decoder.keys(ops), f2.decoder.keys(ops), f3.decoder.keys(ops), f4.decoder.keys(ops) }).flatMap((Function<? super Stream, ? extends Stream<? extends T>>)Function.identity());
                }
                
                @Override
                public String toString() {
                    return String.valueOf(function.decoder) + " * " + String.valueOf(f1.decoder) + " * " + String.valueOf(f2.decoder) + " * " + String.valueOf(f3.decoder) + " * " + String.valueOf(f4.decoder);
                }
            });
        }
        
        @Override
        public <T, R> App<RecordCodecBuilder.Mu<O>, R> map(final Function<? super T, ? extends R> func, final App<RecordCodecBuilder.Mu<O>, T> ts) {
            final RecordCodecBuilder<O, T> unbox = RecordCodecBuilder.unbox(ts);
            final Function<O, T> getter = unbox.getter;
            return new RecordCodecBuilder<O, R>(getter.andThen(func), o -> new MapEncoder.Implementation<R>() {
                private final MapEncoder<T> encoder;
                final /* synthetic */ RecordCodecBuilder val$unbox;
                final /* synthetic */ Object val$o;
                final /* synthetic */ Function val$getter;
                
                {
                    this.encoder = (MapEncoder)this.val$unbox.encoder.apply((O)this.val$o);
                }
                
                @Override
                public <U> RecordBuilder<U> encode(final R input, final DynamicOps<U> ops, final RecordBuilder<U> prefix) {
                    return this.encoder.encode(this.val$getter.apply(this.val$o), ops, prefix);
                }
                
                @Override
                public <U> Stream<U> keys(final DynamicOps<U> ops) {
                    return this.encoder.keys(ops);
                }
                
                @Override
                public String toString() {
                    return String.valueOf(this.encoder) + "[mapped]";
                }
            }, unbox.decoder.map(func));
        }
    }
}
