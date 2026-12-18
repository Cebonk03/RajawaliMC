// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.util.Util;
import java.util.Iterator;
import java.util.Spliterator;
import java.util.Set;
import java.util.function.Function;
import java.util.Collection;
import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import java.util.List;
import net.minecraft.tags.TagKey;
import com.mojang.datafixers.util.Either;
import java.util.stream.Stream;

public interface HolderSet<T> extends Iterable<Holder<T>>
{
    Stream<Holder<T>> stream();
    
    int size();
    
    boolean isBound();
    
    Either<TagKey<T>, List<Holder<T>>> unwrap();
    
    Optional<Holder<T>> getRandomElement(final RandomSource p0);
    
    Holder<T> get(final int p0);
    
    boolean contains(final Holder<T> p0);
    
    boolean canSerializeIn(final HolderOwner<T> p0);
    
    Optional<TagKey<T>> unwrapKey();
    
    @Deprecated
    @VisibleForTesting
    default <T> Named<T> emptyNamed(final HolderOwner<T> owner, final TagKey<T> key) {
        return new Named<T>(owner, key) {
            @Override
            protected List<Holder<T>> contents() {
                throw new UnsupportedOperationException("Tag " + String.valueOf(this.key()) + " can't be dereferenced during construction");
            }
        };
    }
    
    default <T> HolderSet<T> empty() {
        return (HolderSet<T>)Direct.EMPTY;
    }
    
    @SafeVarargs
    default <T> Direct<T> direct(final Holder<T>... contents) {
        return new Direct<T>((List<Holder<T>>)List.of((Holder<T>[])contents));
    }
    
    default <T> Direct<T> direct(final List<? extends Holder<T>> contents) {
        return new Direct<T>(List.copyOf((Collection<? extends Holder<T>>)contents));
    }
    
    @SafeVarargs
    default <E, T> Direct<T> direct(final Function<E, Holder<T>> holderFactory, final E... values) {
        return direct((List<? extends Holder<T>>)Stream.of(values).map((Function<? super E, ?>)holderFactory).toList());
    }
    
    default <E, T> Direct<T> direct(final Function<E, Holder<T>> holderFactory, final Collection<E> values) {
        return direct((List<? extends Holder<T>>)values.stream().map((Function<? super E, ?>)holderFactory).toList());
    }
    
    public static final class Direct<T> extends ListBacked<T>
    {
        static final Direct<?> EMPTY;
        private final List<Holder<T>> contents;
        private Set<Holder<T>> contentsSet;
        
        Direct(final List<Holder<T>> contents) {
            this.contents = contents;
        }
        
        @Override
        protected List<Holder<T>> contents() {
            return this.contents;
        }
        
        @Override
        public boolean isBound() {
            return true;
        }
        
        @Override
        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.right(this.contents);
        }
        
        @Override
        public Optional<TagKey<T>> unwrapKey() {
            return Optional.empty();
        }
        
        @Override
        public boolean contains(final Holder<T> holder) {
            if (this.contentsSet == null) {
                this.contentsSet = Set.copyOf((Collection<? extends Holder<T>>)this.contents);
            }
            return this.contentsSet.contains(holder);
        }
        
        @Override
        public String toString() {
            return "DirectSet[" + String.valueOf(this.contents);
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this != other) {
                if (other instanceof Direct) {
                    final Direct<?> direct = (Direct<?>)other;
                    if (this.contents.equals(direct.contents)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
        
        @Override
        public int hashCode() {
            return this.contents.hashCode();
        }
        
        static {
            EMPTY = new Direct<Object>(List.of());
        }
    }
    
    public abstract static class ListBacked<T> implements HolderSet<T>
    {
        protected abstract List<Holder<T>> contents();
        
        @Override
        public int size() {
            return this.contents().size();
        }
        
        @Override
        public Spliterator<Holder<T>> spliterator() {
            return this.contents().spliterator();
        }
        
        @Override
        public Iterator<Holder<T>> iterator() {
            return this.contents().iterator();
        }
        
        @Override
        public Stream<Holder<T>> stream() {
            return this.contents().stream();
        }
        
        @Override
        public Optional<Holder<T>> getRandomElement(final RandomSource random) {
            return Util.getRandomSafe(this.contents(), random);
        }
        
        @Override
        public Holder<T> get(final int index) {
            return this.contents().get(index);
        }
        
        @Override
        public boolean canSerializeIn(final HolderOwner<T> owner) {
            return true;
        }
    }
    
    public static class Named<T> extends ListBacked<T>
    {
        private final HolderOwner<T> owner;
        private final TagKey<T> key;
        private List<Holder<T>> contents;
        
        Named(final HolderOwner<T> owner, final TagKey<T> key) {
            this.owner = owner;
            this.key = key;
        }
        
        void bind(final List<Holder<T>> contents) {
            this.contents = List.copyOf((Collection<? extends Holder<T>>)contents);
        }
        
        public TagKey<T> key() {
            return this.key;
        }
        
        @Override
        protected List<Holder<T>> contents() {
            if (this.contents == null) {
                throw new IllegalStateException("Trying to access unbound tag '" + String.valueOf(this.key) + "' from registry " + String.valueOf(this.owner));
            }
            return this.contents;
        }
        
        @Override
        public boolean isBound() {
            return this.contents != null;
        }
        
        @Override
        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.left(this.key);
        }
        
        @Override
        public Optional<TagKey<T>> unwrapKey() {
            return Optional.of(this.key);
        }
        
        @Override
        public boolean contains(final Holder<T> holder) {
            return holder.is(this.key);
        }
        
        @Override
        public String toString() {
            return "NamedSet(" + String.valueOf(this.key) + ")[" + String.valueOf(this.contents);
        }
        
        @Override
        public boolean canSerializeIn(final HolderOwner<T> owner) {
            return this.owner.canSerializeIn(owner);
        }
    }
}
