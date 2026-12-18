// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.Optional;
import java.util.function.Supplier;
import com.mojang.datafixers.kinds.App;

public sealed interface DataResult<R> extends App<DataResult.Mu, R> permits Success, Error
{
    default <R> DataResult<R> unbox(final App<DataResult.Mu, R> box) {
        return (DataResult)box;
    }
    
    default <R> DataResult<R> success(final R result) {
        return success(result, Lifecycle.experimental());
    }
    
    default <R> DataResult<R> error(final Supplier<String> message, final R partialResult) {
        return error(message, partialResult, Lifecycle.experimental());
    }
    
    default <R> DataResult<R> error(final Supplier<String> message) {
        return error(message, Lifecycle.experimental());
    }
    
    default <R> DataResult<R> success(final R result, final Lifecycle lifecycle) {
        return new Success<R>(result, lifecycle);
    }
    
    default <R> DataResult<R> error(final Supplier<String> message, final R partialResult, final Lifecycle lifecycle) {
        return new Error<R>(message, Optional.of(partialResult), lifecycle);
    }
    
    default <R> DataResult<R> error(final Supplier<String> message, final Lifecycle lifecycle) {
        return new Error<R>(message, Optional.empty(), lifecycle);
    }
    
    default <K, V> Function<K, DataResult<V>> partialGet(final Function<K, V> partialGet, final Supplier<String> errorPrefix) {
        return (Function<K, DataResult<V>>)(name -> Optional.ofNullable(partialGet.apply(name)).map((Function<? super Object, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> error(() -> (String)errorPrefix.get() + String.valueOf(name))));
    }
    
    default Instance instance() {
        return Instance.INSTANCE;
    }
    
    default String appendMessages(final String first, final String second) {
        return first + "; " + second;
    }
    
    Optional<R> result();
    
    Optional<Error<R>> error();
    
    Lifecycle lifecycle();
    
    boolean hasResultOrPartial();
    
    Optional<R> resultOrPartial(final Consumer<String> p0);
    
    Optional<R> resultOrPartial();
    
     <E extends Throwable> R getOrThrow(final Function<String, E> p0) throws E, Throwable;
    
     <E extends Throwable> R getPartialOrThrow(final Function<String, E> p0) throws E, Throwable;
    
    default R getOrThrow() {
        return this.getOrThrow(IllegalStateException::new);
    }
    
    default R getPartialOrThrow() {
        return this.getPartialOrThrow(IllegalStateException::new);
    }
    
     <T> DataResult<T> map(final Function<? super R, ? extends T> p0);
    
     <T> T mapOrElse(final Function<? super R, ? extends T> p0, final Function<? super Error<R>, ? extends T> p1);
    
    DataResult<R> ifSuccess(final Consumer<? super R> p0);
    
    DataResult<R> ifError(final Consumer<? super Error<R>> p0);
    
    DataResult<R> promotePartial(final Consumer<String> p0);
    
     <R2> DataResult<R2> flatMap(final Function<? super R, ? extends DataResult<R2>> p0);
    
     <R2> DataResult<R2> ap(final DataResult<Function<R, R2>> p0);
    
    default <R2, S> DataResult<S> apply2(final BiFunction<R, R2, S> function, final DataResult<R2> second) {
        return unbox((App<DataResult.Mu, S>)((Applicative<DataResult.Mu, Mu>)instance()).apply2((BiFunction<R, R2, R>)function, this, second));
    }
    
    default <R2, S> DataResult<S> apply2stable(final BiFunction<R, R2, S> function, final DataResult<R2> second) {
        final Applicative<DataResult.Mu, Instance.Mu> instance = instance();
        final DataResult<BiFunction<R, R2, S>> f = (DataResult<BiFunction<R, R2, S>>)unbox((App<DataResult.Mu, BiFunction<BiFunction<R, R2, S>, R2, S>>)instance.point((R)function)).setLifecycle(Lifecycle.stable());
        return unbox((App<DataResult.Mu, S>)instance.ap2((App<DataResult.Mu, BiFunction<Object, Object, R>>)f, (App<DataResult.Mu, Object>)this, (App<DataResult.Mu, Object>)second));
    }
    
    default <R2, R3, S> DataResult<S> apply3(final Function3<R, R2, R3, S> function, final DataResult<R2> second, final DataResult<R3> third) {
        return unbox((App<DataResult.Mu, S>)((Applicative<DataResult.Mu, Mu>)instance()).apply3((Function3<R, R2, R3, R>)function, this, second, third));
    }
    
    DataResult<R> setPartial(final Supplier<R> p0);
    
    DataResult<R> setPartial(final R p0);
    
    DataResult<R> mapError(final UnaryOperator<String> p0);
    
    DataResult<R> setLifecycle(final Lifecycle p0);
    
    default DataResult<R> addLifecycle(final Lifecycle lifecycle) {
        return this.setLifecycle(this.lifecycle().add(lifecycle));
    }
    
    boolean isSuccess();
    
    default boolean isError() {
        return !this.isSuccess();
    }
    
    record Success<R>(R value, Lifecycle lifecycle) implements DataResult<R> {
        @Override
        public Optional<R> result() {
            return Optional.of(this.value);
        }
        
        @Override
        public Optional<Error<R>> error() {
            return Optional.empty();
        }
        
        @Override
        public boolean hasResultOrPartial() {
            return true;
        }
        
        @Override
        public Optional<R> resultOrPartial(final Consumer<String> onError) {
            return Optional.of(this.value);
        }
        
        @Override
        public Optional<R> resultOrPartial() {
            return Optional.of(this.value);
        }
        
        @Override
        public <E extends Throwable> R getOrThrow(final Function<String, E> exceptionSupplier) throws E, Throwable {
            return this.value;
        }
        
        @Override
        public <E extends Throwable> R getPartialOrThrow(final Function<String, E> exceptionSupplier) throws E, Throwable {
            return this.value;
        }
        
        @Override
        public <T> DataResult<T> map(final Function<? super R, ? extends T> function) {
            return new Success<T>((T)function.apply(this.value), this.lifecycle);
        }
        
        @Override
        public <T> T mapOrElse(final Function<? super R, ? extends T> successFunction, final Function<? super Error<R>, ? extends T> errorFunction) {
            return (T)successFunction.apply(this.value);
        }
        
        @Override
        public DataResult<R> ifSuccess(final Consumer<? super R> ifSuccess) {
            ifSuccess.accept(this.value);
            return this;
        }
        
        @Override
        public DataResult<R> ifError(final Consumer<? super Error<R>> ifError) {
            return this;
        }
        
        @Override
        public DataResult<R> promotePartial(final Consumer<String> onError) {
            return this;
        }
        
        @Override
        public <R2> DataResult<R2> flatMap(final Function<? super R, ? extends DataResult<R2>> function) {
            return ((DataResult)function.apply(this.value)).addLifecycle(this.lifecycle);
        }
        
        @Override
        public <R2> DataResult<R2> ap(final DataResult<Function<R, R2>> functionResult) {
            final Lifecycle combinedLifecycle = this.lifecycle.add(functionResult.lifecycle());
            if (functionResult instanceof final Success success) {
                final Success<Function<R, R2>> funcSuccess = success;
                return new Success<R2>(funcSuccess.value.apply(this.value), combinedLifecycle);
            }
            if (functionResult instanceof final Error error) {
                final Error<Function<R, R2>> funcError = error;
                return new Error<R2>(funcError.messageSupplier, funcError.partialValue.map(f -> f.apply(this.value)), combinedLifecycle);
            }
            throw new UnsupportedOperationException();
        }
        
        @Override
        public DataResult<R> setPartial(final Supplier<R> partial) {
            return this;
        }
        
        @Override
        public DataResult<R> setPartial(final R partial) {
            return this;
        }
        
        @Override
        public DataResult<R> mapError(final UnaryOperator<String> function) {
            return this;
        }
        
        @Override
        public DataResult<R> setLifecycle(final Lifecycle lifecycle) {
            if (this.lifecycle.equals(lifecycle)) {
                return this;
            }
            return new Success(this.value, lifecycle);
        }
        
        @Override
        public boolean isSuccess() {
            return true;
        }
        
        @Override
        public String toString() {
            return "DataResult.Success[" + String.valueOf(this.value);
        }
    }
    
    record Error<R>(Supplier<String> messageSupplier, Optional<R> partialValue, Lifecycle lifecycle) implements DataResult<R> {
        public String message() {
            return this.messageSupplier.get();
        }
        
        @Override
        public Optional<R> result() {
            return Optional.empty();
        }
        
        @Override
        public Optional<Error<R>> error() {
            return Optional.of(this);
        }
        
        @Override
        public boolean hasResultOrPartial() {
            return this.partialValue.isPresent();
        }
        
        @Override
        public Optional<R> resultOrPartial(final Consumer<String> onError) {
            onError.accept(this.messageSupplier.get());
            return this.partialValue;
        }
        
        @Override
        public Optional<R> resultOrPartial() {
            return this.partialValue;
        }
        
        @Override
        public <E extends Throwable> R getOrThrow(final Function<String, E> exceptionSupplier) throws E, Throwable {
            throw exceptionSupplier.apply(this.message());
        }
        
        @Override
        public <E extends Throwable> R getPartialOrThrow(final Function<String, E> exceptionSupplier) throws E, Throwable {
            if (this.partialValue.isPresent()) {
                return this.partialValue.get();
            }
            throw exceptionSupplier.apply(this.message());
        }
        
        @Override
        public <T> Error<T> map(final Function<? super R, ? extends T> function) {
            if (this.partialValue.isEmpty()) {
                return (Error<T>)this;
            }
            return new Error<T>(this.messageSupplier, this.partialValue.map(function), this.lifecycle);
        }
        
        @Override
        public <T> T mapOrElse(final Function<? super R, ? extends T> successFunction, final Function<? super Error<R>, ? extends T> errorFunction) {
            return (T)errorFunction.apply(this);
        }
        
        @Override
        public DataResult<R> ifSuccess(final Consumer<? super R> ifSuccess) {
            return this;
        }
        
        @Override
        public DataResult<R> ifError(final Consumer<? super Error<R>> ifError) {
            ifError.accept(this);
            return this;
        }
        
        @Override
        public DataResult<R> promotePartial(final Consumer<String> onError) {
            onError.accept(this.messageSupplier.get());
            return this.partialValue.map(value -> new Success(value, this.lifecycle)).orElse(this);
        }
        
        @Override
        public <R2> Error<R2> flatMap(final Function<? super R, ? extends DataResult<R2>> function) {
            if (this.partialValue.isEmpty()) {
                return (Error<R2>)this;
            }
            final DataResult<R2> second = (DataResult<R2>)function.apply(this.partialValue.get());
            final Lifecycle combinedLifecycle = this.lifecycle.add(second.lifecycle());
            if (second instanceof final Success success) {
                final Success<R2> secondSuccess = success;
                return new Error<R2>(this.messageSupplier, Optional.of(secondSuccess.value), combinedLifecycle);
            }
            if (second instanceof final Error error) {
                final Error<R2> secondError = error;
                return new Error<R2>(() -> DataResult.appendMessages(this.messageSupplier.get(), secondError.messageSupplier.get()), secondError.partialValue, combinedLifecycle);
            }
            throw new UnsupportedOperationException();
        }
        
        @Override
        public <R2> Error<R2> ap(final DataResult<Function<R, R2>> functionResult) {
            final Lifecycle combinedLifecycle = this.lifecycle.add(functionResult.lifecycle());
            if (functionResult instanceof final Success success) {
                final Success<Function<R, R2>> func = success;
                return new Error<R2>(this.messageSupplier, this.partialValue.map((Function<? super R, ? extends R2>)func.value), combinedLifecycle);
            }
            if (functionResult instanceof final Error error) {
                final Error<Function<R, R2>> funcError = error;
                return new Error<R2>(() -> DataResult.appendMessages(this.messageSupplier.get(), funcError.messageSupplier.get()), this.partialValue.flatMap(a -> funcError.partialValue.map(f -> f.apply(a))), combinedLifecycle);
            }
            throw new UnsupportedOperationException();
        }
        
        @Override
        public Error<R> setPartial(final Supplier<R> partial) {
            return this.setPartial(partial.get());
        }
        
        @Override
        public Error<R> setPartial(final R partial) {
            return new Error<R>(this.messageSupplier, Optional.of(partial), this.lifecycle);
        }
        
        @Override
        public Error<R> mapError(final UnaryOperator<String> function) {
            return new Error<R>(() -> function.apply(this.messageSupplier.get()), this.partialValue, this.lifecycle);
        }
        
        @Override
        public Error<R> setLifecycle(final Lifecycle lifecycle) {
            if (this.lifecycle.equals(lifecycle)) {
                return this;
            }
            return new Error<R>(this.messageSupplier, this.partialValue, lifecycle);
        }
        
        @Override
        public boolean isSuccess() {
            return false;
        }
        
        @Override
        public String toString() {
            return "DataResult.Error['" + this.message() + "'" + (String)this.partialValue.map(value -> /* invokedynamic(!) */ProcyonInvokeDynamicHelper_17.invoke(String.valueOf(value))).orElse("");
        }
        
        // This helper class was generated by Procyon to approximate the behavior of an
        // 'invokedynamic' instruction that it doesn't know how to interpret.
        private static final class ProcyonInvokeDynamicHelper_17
        {
            private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
            private static MethodHandle handle;
            private static volatile int fence;
            
            private static MethodHandle handle() {
                final MethodHandle handle = ProcyonInvokeDynamicHelper_17.handle;
                if (handle != null)
                    return handle;
                return ProcyonInvokeDynamicHelper_17.ensureHandle();
            }
            
            private static MethodHandle ensureHandle() {
                ProcyonInvokeDynamicHelper_17.fence = 0;
                MethodHandle handle = ProcyonInvokeDynamicHelper_17.handle;
                if (handle == null) {
                    MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_17.LOOKUP;
                    try {
                        handle = ((CallSite)StringConcatFactory.makeConcatWithConstants(lookup, "makeConcatWithConstants", MethodType.methodType(String.class, String.class), ": \u0001")).dynamicInvoker();
                    }
                    catch (Throwable t) {
                        throw new UndeclaredThrowableException(t);
                    }
                    ProcyonInvokeDynamicHelper_17.fence = 1;
                    ProcyonInvokeDynamicHelper_17.handle = handle;
                    ProcyonInvokeDynamicHelper_17.fence = 0;
                }
                return handle;
            }
            
            private static String invoke(String p0) {
                try {
                    return ProcyonInvokeDynamicHelper_17.handle().invokeExact(p0);
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
            }
        }
    }
    
    public enum Instance implements Applicative<DataResult.Mu, Instance.Mu>
    {
        INSTANCE;
        
        @Override
        public <T, R> App<DataResult.Mu, R> map(final Function<? super T, ? extends R> func, final App<DataResult.Mu, T> ts) {
            return (App<DataResult.Mu, R>)DataResult.unbox(ts).map((Function<? super T, ?>)func);
        }
        
        @Override
        public <A> App<DataResult.Mu, A> point(final A a) {
            return DataResult.success(a);
        }
        
        @Override
        public <A, R> Function<App<DataResult.Mu, A>, App<DataResult.Mu, R>> lift1(final App<DataResult.Mu, Function<A, R>> function) {
            return (Function<App<DataResult.Mu, A>, App<DataResult.Mu, R>>)(fa -> this.ap((App<DataResult.Mu, Function<Object, Object>>)function, fa));
        }
        
        @Override
        public <A, R> App<DataResult.Mu, R> ap(final App<DataResult.Mu, Function<A, R>> func, final App<DataResult.Mu, A> arg) {
            return (App<DataResult.Mu, R>)DataResult.unbox(arg).ap((DataResult<Function<A, Object>>)DataResult.unbox((App<DataResult.Mu, Function<A, R2>>)func));
        }
        
        @Override
        public <A, B, R> App<DataResult.Mu, R> ap2(final App<DataResult.Mu, BiFunction<A, B, R>> func, final App<DataResult.Mu, A> a, final App<DataResult.Mu, B> b) {
            final DataResult<BiFunction<A, B, R>> fr = DataResult.unbox(func);
            final DataResult<A> ra = DataResult.unbox(a);
            final DataResult<B> rb = DataResult.unbox(b);
            if (fr.result().isPresent() && ra.result().isPresent() && rb.result().isPresent()) {
                return new Success<R>(fr.result().get().apply(ra.result().get(), rb.result().get()), fr.lifecycle().add(ra.lifecycle()).add(rb.lifecycle()));
            }
            return super.ap2(func, a, b);
        }
        
        @Override
        public <T1, T2, T3, R> App<DataResult.Mu, R> ap3(final App<DataResult.Mu, Function3<T1, T2, T3, R>> func, final App<DataResult.Mu, T1> t1, final App<DataResult.Mu, T2> t2, final App<DataResult.Mu, T3> t3) {
            final DataResult<Function3<T1, T2, T3, R>> fr = DataResult.unbox(func);
            final DataResult<T1> dr1 = DataResult.unbox(t1);
            final DataResult<T2> dr2 = DataResult.unbox(t2);
            final DataResult<T3> dr3 = DataResult.unbox(t3);
            if (fr.result().isPresent() && dr1.result().isPresent() && dr2.result().isPresent() && dr3.result().isPresent()) {
                return new Success<R>(fr.result().get().apply(dr1.result().get(), dr2.result().get(), dr3.result().get()), fr.lifecycle().add(dr1.lifecycle()).add(dr2.lifecycle()).add(dr3.lifecycle()));
            }
            return super.ap3(func, t1, t2, t3);
        }
    }
}
