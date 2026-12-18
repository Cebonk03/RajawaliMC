// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.random;

import java.util.Iterator;
import java.util.Arrays;
import com.google.common.collect.ImmutableList;
import java.util.Objects;
import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import com.google.common.collect.Lists;
import java.util.function.Function;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.Collection;
import com.universeprojects.util.collection.lists.HashedReferenceList;
import java.util.List;

public class WeightedList<E>
{
    private static final int FLAT_THRESHOLD = 64;
    private final int totalWeight;
    private final List<Weighted<E>> items;
    private final Selector<E> selector;
    
    protected WeightedList(final List<? extends Weighted<E>> items) {
        this.items = (List<Weighted<E>>)((items.size() > 4) ? new HashedReferenceList<Weighted<E>>(items) : new ReferenceArrayList<Weighted<E>>(items));
        this.totalWeight = WeightedRandom.getTotalWeight(items, Weighted::weight);
        if (this.totalWeight == 0) {
            this.selector = null;
        }
        else if (this.totalWeight < 64) {
            this.selector = new Flat<E>(this.items, this.totalWeight);
        }
        else {
            this.selector = new Compact<E>(this.items);
        }
    }
    
    public static <E> WeightedList<E> of() {
        return new WeightedList<E>(List.of());
    }
    
    public static <E> WeightedList<E> of(final E element) {
        return new WeightedList<E>((List<? extends Weighted<E>>)List.of(new Weighted((E)element, 1)));
    }
    
    @SafeVarargs
    public static <E> WeightedList<E> of(final Weighted<E>... items) {
        return new WeightedList<E>((List<? extends Weighted<E>>)List.of((Weighted<E>[])items));
    }
    
    public static <E> WeightedList<E> of(final List<Weighted<E>> items) {
        return new WeightedList<E>(items);
    }
    
    public static <E> Builder<E> builder() {
        return new Builder<E>();
    }
    
    public boolean isEmpty() {
        return this.items.isEmpty();
    }
    
    public <T> WeightedList<T> map(final Function<E, T> mapper) {
        return new WeightedList<T>(Lists.transform(this.items, weighted -> weighted.map(mapper)));
    }
    
    public Optional<E> getRandom(final RandomSource random) {
        if (this.selector == null) {
            return Optional.empty();
        }
        final int randomInt = random.nextInt(this.totalWeight);
        return Optional.of(this.selector.get(randomInt));
    }
    
    public E getRandomOrThrow(final RandomSource random) {
        if (this.selector == null) {
            throw new IllegalStateException("Weighted list has no elements");
        }
        final int randomInt = random.nextInt(this.totalWeight);
        return this.selector.get(randomInt);
    }
    
    public List<Weighted<E>> unwrap() {
        return this.items;
    }
    
    public static <E> Codec<WeightedList<E>> codec(final Codec<E> elementCodec) {
        return Weighted.codec(elementCodec).listOf().xmap((Function<? super List<Weighted<E>>, ? extends WeightedList<E>>)WeightedList::of, (Function<? super WeightedList<E>, ? extends List<Weighted<E>>>)WeightedList::unwrap);
    }
    
    public static <E> Codec<WeightedList<E>> codec(final MapCodec<E> elementCodec) {
        return Weighted.codec(elementCodec).listOf().xmap((Function<? super List<Weighted<E>>, ? extends WeightedList<E>>)WeightedList::of, (Function<? super WeightedList<E>, ? extends List<Weighted<E>>>)WeightedList::unwrap);
    }
    
    public static <E> Codec<WeightedList<E>> nonEmptyCodec(final Codec<E> elementCodec) {
        return ExtraCodecs.nonEmptyList(Weighted.codec(elementCodec).listOf()).xmap((Function<? super List<Weighted<E>>, ? extends WeightedList<E>>)WeightedList::of, (Function<? super WeightedList<E>, ? extends List<Weighted<E>>>)WeightedList::unwrap);
    }
    
    public static <E> Codec<WeightedList<E>> nonEmptyCodec(final MapCodec<E> elementCodec) {
        return ExtraCodecs.nonEmptyList(Weighted.codec(elementCodec).listOf()).xmap((Function<? super List<Weighted<E>>, ? extends WeightedList<E>>)WeightedList::of, (Function<? super WeightedList<E>, ? extends List<Weighted<E>>>)WeightedList::unwrap);
    }
    
    public static <E, B extends ByteBuf> StreamCodec<B, WeightedList<E>> streamCodec(final StreamCodec<B, E> elementCodec) {
        return Weighted.streamCodec(elementCodec).apply(ByteBufCodecs.list()).map((Function<? super List<Weighted<E>>, ? extends WeightedList<E>>)WeightedList::of, (Function<? super WeightedList<E>, ? extends List<Weighted<E>>>)WeightedList::unwrap);
    }
    
    public boolean contains(final E element) {
        for (int itr = 0, len = this.items.size(); itr < len; ++itr) {
            if (this.items.get(itr).value().equals(element)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof WeightedList) {
                final WeightedList<?> weightedList = (WeightedList<?>)other;
                if (this.totalWeight == weightedList.totalWeight && Objects.equals(this.items, weightedList.items)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        final int i = this.totalWeight;
        return 31 * i + this.items.hashCode();
    }
    
    public static class Builder<E>
    {
        protected final ImmutableList.Builder<Weighted<E>> result;
        
        public Builder() {
            this.result = ImmutableList.builder();
        }
        
        public Builder<E> add(final E element) {
            return this.add(element, 1);
        }
        
        public Builder<E> add(final E element, final int weight) {
            this.result.add(new Weighted<E>(element, weight));
            return this;
        }
        
        public WeightedList<E> build() {
            return new WeightedList<E>(this.result.build());
        }
    }
    
    static class Compact<E> implements Selector<E>
    {
        private final Weighted<?>[] entries;
        
        Compact(final List<Weighted<E>> entries) {
            this.entries = entries.toArray(Weighted[]::new);
        }
        
        @Override
        public E get(int index) {
            for (final Weighted<?> weighted : this.entries) {
                index -= weighted.weight();
                if (index < 0) {
                    return (E)weighted.value();
                }
            }
            throw new IllegalStateException(index + " exceeded total weight");
        }
    }
    
    static class Flat<E> implements Selector<E>
    {
        private final Object[] entries;
        
        Flat(final List<Weighted<E>> entries, final int size) {
            this.entries = new Object[size];
            int i = 0;
            for (final Weighted<E> weighted : entries) {
                final int weight = weighted.weight();
                Arrays.fill(this.entries, i, i + weight, weighted.value());
                i += weight;
            }
        }
        
        @Override
        public E get(final int index) {
            return (E)this.entries[index];
        }
    }
    
    interface Selector<E>
    {
        E get(final int p0);
    }
}
