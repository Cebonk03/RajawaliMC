// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import com.mojang.serialization.OptionalDynamic;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.stream.Stream;
import java.util.Comparator;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import com.google.common.collect.Lists;
import net.minecraft.util.RandomSource;
import java.util.List;

public class ShufflingList<U> implements Iterable<U>
{
    protected final List<WeightedEntry<U>> entries;
    private final RandomSource random;
    private final boolean isUnsafe;
    
    public ShufflingList() {
        this(true);
    }
    
    public ShufflingList(final boolean isUnsafe) {
        this.random = RandomSource.create();
        this.isUnsafe = isUnsafe;
        this.entries = (List<WeightedEntry<U>>)Lists.newArrayList();
    }
    
    private ShufflingList(final List<WeightedEntry<U>> entries) {
        this(entries, true);
    }
    
    private ShufflingList(final List<WeightedEntry<U>> entries, final boolean isUnsafe) {
        this.random = RandomSource.create();
        this.isUnsafe = isUnsafe;
        this.entries = (List<WeightedEntry<U>>)Lists.newArrayList((Iterable<?>)entries);
    }
    
    public static <U> Codec<ShufflingList<U>> codec(final Codec<U> codec) {
        return WeightedEntry.codec(codec).listOf().xmap((Function<? super List<WeightedEntry<U>>, ? extends ShufflingList<U>>)ShufflingList::new, list -> list.entries);
    }
    
    public ShufflingList<U> add(final U data, final int weight) {
        this.entries.add(new WeightedEntry<U>(data, weight));
        return this;
    }
    
    public ShufflingList<U> shuffle() {
        final List<WeightedEntry<U>> list = (List<WeightedEntry<U>>)(this.isUnsafe ? Lists.newArrayList((Iterable<?>)this.entries) : this.entries);
        list.forEach(entry -> entry.setRandom(this.random.nextFloat()));
        list.sort(Comparator.comparingDouble(WeightedEntry::getRandWeight));
        return this.isUnsafe ? new ShufflingList<U>(list, this.isUnsafe) : this;
    }
    
    public Stream<U> stream() {
        return this.entries.stream().map((Function<? super Object, ? extends U>)WeightedEntry::getData);
    }
    
    @Override
    public Iterator<U> iterator() {
        return Iterators.transform(this.entries.iterator(), (com.google.common.base.Function<? super WeightedEntry<U>, ? extends U>)WeightedEntry::getData);
    }
    
    @Override
    public String toString() {
        return "ShufflingList[" + String.valueOf(this.entries);
    }
    
    public static class WeightedEntry<T>
    {
        final T data;
        final int weight;
        private double randWeight;
        
        WeightedEntry(final T data, final int weight) {
            this.weight = weight;
            this.data = data;
        }
        
        private double getRandWeight() {
            return this.randWeight;
        }
        
        void setRandom(final float chance) {
            this.randWeight = -Math.pow(chance, 1.0f / this.weight);
        }
        
        public T getData() {
            return this.data;
        }
        
        public int getWeight() {
            return this.weight;
        }
        
        @Override
        public String toString() {
            return this.weight + ":" + String.valueOf(this.data);
        }
        
        public static <E> Codec<WeightedEntry<E>> codec(final Codec<E> codec) {
            return new Codec<WeightedEntry<E>>() {
                @Override
                public <T> DataResult<Pair<WeightedEntry<E>, T>> decode(final DynamicOps<T> ops, final T input) {
                    final Dynamic<T> dynamic = new Dynamic<T>(ops, input);
                    final OptionalDynamic<T> value = dynamic.get("data");
                    final Codec val$codec = codec;
                    Objects.requireNonNull(val$codec);
                    return (DataResult<Pair<WeightedEntry<E>, T>>)value.flatMap((Function<? super Dynamic<T>, ? extends DataResult<Object>>)val$codec::parse).map(object -> new WeightedEntry((T)object, dynamic.get("weight").asInt(1))).map(weightedEntry -> Pair.of(weightedEntry, ops.empty()));
                }
                
                @Override
                public <T> DataResult<T> encode(final WeightedEntry<E> input, final DynamicOps<T> ops, final T prefix) {
                    return ops.mapBuilder().add("weight", ops.createInt(input.weight)).add("data", codec.encodeStart(ops, input.data)).build(prefix);
                }
            };
        }
    }
}
