// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.util.function.Function;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface ChunkResult<T>
{
    default <T> ChunkResult<T> of(final T value) {
        return new Success<T>(value);
    }
    
    default <T> ChunkResult<T> error(final String error) {
        return error(() -> error);
    }
    
    default <T> ChunkResult<T> error(final Supplier<String> errorSupplier) {
        return new Fail<T>(errorSupplier);
    }
    
    boolean isSuccess();
    
    T orElse(final T p0);
    
    default <R> R orElse(final ChunkResult<? extends R> chunkResult, final R orElse) {
        final R object = (R)chunkResult.orElse(null);
        return (object != null) ? object : orElse;
    }
    
    String getError();
    
    ChunkResult<T> ifSuccess(final Consumer<T> p0);
    
     <R> ChunkResult<R> map(final Function<T, R> p0);
    
     <E extends Throwable> T orElseThrow(final Supplier<E> p0) throws E, Throwable;
    
    record Fail<T>(Supplier<String> error) implements ChunkResult<T> {
        @Override
        public boolean isSuccess() {
            return false;
        }
        
        @Override
        public T orElse(final T value) {
            return value;
        }
        
        @Override
        public String getError() {
            return this.error.get();
        }
        
        @Override
        public ChunkResult<T> ifSuccess(final Consumer<T> action) {
            return this;
        }
        
        @Override
        public <R> ChunkResult<R> map(final Function<T, R> mappingFunction) {
            return new Fail<R>(this.error);
        }
        
        @Override
        public <E extends Throwable> T orElseThrow(final Supplier<E> exceptionSupplier) throws E, Throwable {
            throw exceptionSupplier.get();
        }
    }
    
    record Success<T>(T value) implements ChunkResult<T> {
        @Override
        public boolean isSuccess() {
            return true;
        }
        
        @Override
        public T orElse(final T value) {
            return this.value;
        }
        
        @Override
        public String getError() {
            return null;
        }
        
        @Override
        public ChunkResult<T> ifSuccess(final Consumer<T> action) {
            action.accept(this.value);
            return this;
        }
        
        @Override
        public <R> ChunkResult<R> map(final Function<T, R> mappingFunction) {
            return new Success<R>(mappingFunction.apply(this.value));
        }
        
        @Override
        public <E extends Throwable> T orElseThrow(final Supplier<E> exceptionSupplier) throws E, Throwable {
            return this.value;
        }
    }
}
