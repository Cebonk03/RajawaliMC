// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.util;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.CocartesianLike;
import com.mojang.datafixers.kinds.Traversable;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Objects;
import com.mojang.datafixers.kinds.K1;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import com.mojang.datafixers.kinds.App;

public abstract class Either<L, R> implements App<Mu<R>, L>
{
    public static <L, R> Either<L, R> unbox(final App<Mu<R>, L> box) {
        return (Either)box;
    }
    
    private Either() {
    }
    
    public abstract <C, D> Either<C, D> mapBoth(final Function<? super L, ? extends C> p0, final Function<? super R, ? extends D> p1);
    
    public abstract <T> T map(final Function<? super L, ? extends T> p0, final Function<? super R, ? extends T> p1);
    
    public abstract Either<L, R> ifLeft(final Consumer<? super L> p0);
    
    public abstract Either<L, R> ifRight(final Consumer<? super R> p0);
    
    public abstract Optional<L> left();
    
    public abstract Optional<R> right();
    
    public <T> Either<T, R> mapLeft(final Function<? super L, ? extends T> l) {
        return this.map(t -> left(l.apply(t)), (Function<? super R, ? extends Either<T, R>>)Either::right);
    }
    
    public <T> Either<L, T> mapRight(final Function<? super R, ? extends T> l) {
        return this.map((Function<? super L, ? extends Either<L, T>>)Either::left, t -> right(l.apply(t)));
    }
    
    public static <L, R> Either<L, R> left(final L value) {
        return new Left<L, R>(value);
    }
    
    public static <L, R> Either<L, R> right(final R value) {
        return new Right<L, R>(value);
    }
    
    public L orThrow() {
        return this.map(l -> l, r -> {
            if (r instanceof final Throwable t) {
                throw new RuntimeException(t);
            }
            else {
                throw new RuntimeException(r.toString());
            }
        });
    }
    
    public Either<R, L> swap() {
        return this.map((Function<? super L, ? extends Either>)Either::right, (Function<? super R, ? extends Either>)Either::left);
    }
    
    public <L2> Either<L2, R> flatMap(final Function<L, Either<L2, R>> function) {
        return this.map((Function<? super L, ? extends Either<L2, R>>)function, (Function<? super R, ? extends Either<L2, R>>)Either::right);
    }
    
    public static <U> U unwrap(final Either<? extends U, ? extends U> either) {
        return either.map((Function<? super U, ? extends U>)Function.identity(), (Function<? super U, ? extends U>)Function.identity());
    }
    
    public static final class Mu<R> implements K1
    {
    }
    
    private static final class Left<L, R> extends Either<L, R>
    {
        private final L value;
        private Optional<L> valueOptional;
        
        public Left(final L value) {
            this.value = value;
        }
        
        @Override
        public <C, D> Either<C, D> mapBoth(final Function<? super L, ? extends C> f1, final Function<? super R, ? extends D> f2) {
            return new Left<C, D>((C)f1.apply(this.value));
        }
        
        @Override
        public <T> T map(final Function<? super L, ? extends T> l, final Function<? super R, ? extends T> r) {
            return (T)l.apply(this.value);
        }
        
        @Override
        public Either<L, R> ifLeft(final Consumer<? super L> consumer) {
            consumer.accept(this.value);
            return this;
        }
        
        @Override
        public Either<L, R> ifRight(final Consumer<? super R> consumer) {
            return this;
        }
        
        @Override
        public Optional<L> left() {
            return (this.valueOptional == null) ? (this.valueOptional = Optional.of(this.value)) : this.valueOptional;
        }
        
        @Override
        public Optional<R> right() {
            return Optional.empty();
        }
        
        @Override
        public String toString() {
            return "Left[" + String.valueOf(this.value);
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final Left<?, ?> left = (Left<?, ?>)o;
            return Objects.equals(this.value, left.value);
        }
        
        @Override
        public int hashCode() {
            return this.value.hashCode();
        }
    }
    
    private static final class Right<L, R> extends Either<L, R>
    {
        private final R value;
        private Optional<R> valueOptional;
        
        public Right(final R value) {
            this.value = value;
        }
        
        @Override
        public <C, D> Either<C, D> mapBoth(final Function<? super L, ? extends C> f1, final Function<? super R, ? extends D> f2) {
            return new Right<C, D>((D)f2.apply(this.value));
        }
        
        @Override
        public <T> T map(final Function<? super L, ? extends T> l, final Function<? super R, ? extends T> r) {
            return (T)r.apply(this.value);
        }
        
        @Override
        public Either<L, R> ifLeft(final Consumer<? super L> consumer) {
            return this;
        }
        
        @Override
        public Either<L, R> ifRight(final Consumer<? super R> consumer) {
            consumer.accept(this.value);
            return this;
        }
        
        @Override
        public Optional<L> left() {
            return Optional.empty();
        }
        
        @Override
        public Optional<R> right() {
            return (this.valueOptional == null) ? (this.valueOptional = Optional.of(this.value)) : this.valueOptional;
        }
        
        @Override
        public String toString() {
            return "Right[" + String.valueOf(this.value);
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final Right<?, ?> right = (Right<?, ?>)o;
            return Objects.equals(this.value, right.value);
        }
        
        @Override
        public int hashCode() {
            return this.value.hashCode();
        }
    }
    
    public static final class Instance<R2> implements Applicative<Either.Mu<R2>, Mu<R2>>, Traversable<Either.Mu<R2>, Mu<R2>>, CocartesianLike<Either.Mu<R2>, R2, Mu<R2>>
    {
        public <T, R> App<Either.Mu<R2>, R> map(final Function<? super T, ? extends R> func, final App<Either.Mu<R2>, T> ts) {
            return (App<Either.Mu<R2>, R>)Either.unbox(ts).mapLeft((Function<? super T, ?>)func);
        }
        
        @Override
        public <A> App<Either.Mu<R2>, A> point(final A a) {
            return (App<Either.Mu<R2>, A>)Either.left(a);
        }
        
        @Override
        public <A, R> Function<App<Either.Mu<R2>, A>, App<Either.Mu<R2>, R>> lift1(final App<Either.Mu<R2>, Function<A, R>> function) {
            return (Function<App<Either.Mu<R2>, A>, App<Either.Mu<R2>, R>>)(a -> Either.unbox((App<Either.Mu<Object>, Object>)function).flatMap(f -> Either.unbox((App<Either.Mu<Object>, Object>)a).mapLeft((Function<? super Object, ?>)f)));
        }
        
        @Override
        public <A, B, R> BiFunction<App<Either.Mu<R2>, A>, App<Either.Mu<R2>, B>, App<Either.Mu<R2>, R>> lift2(final App<Either.Mu<R2>, BiFunction<A, B, R>> function) {
            return (BiFunction<App<Either.Mu<R2>, A>, App<Either.Mu<R2>, B>, App<Either.Mu<R2>, R>>)((a, b) -> Either.unbox((App<Either.Mu<Object>, Object>)function).flatMap(f -> Either.unbox((App<Either.Mu<Object>, Object>)a).flatMap(av -> Either.unbox((App<Either.Mu<Object>, Object>)b).mapLeft(bv -> f.apply(av, bv)))));
        }
        
        public <F extends K1, A, B> App<F, App<Either.Mu<R2>, B>> traverse(final Applicative<F, ?> applicative, final Function<A, App<F, B>> function, final App<Either.Mu<R2>, A> input) {
            return Either.unbox(input).map(l -> {
                final App<Object, Object> b = function.apply(l);
                return applicative.ap(Either::left, b);
            }, r -> applicative.point(Either.right(r)));
        }
        
        public <A> App<Either.Mu<R2>, A> to(final App<Either.Mu<R2>, A> input) {
            return input;
        }
        
        public <A> App<Either.Mu<R2>, A> from(final App<Either.Mu<R2>, A> input) {
            return input;
        }
        
        public static final class Mu<R2> implements Applicative.Mu, Traversable.Mu, CocartesianLike.Mu
        {
        }
    }
}
