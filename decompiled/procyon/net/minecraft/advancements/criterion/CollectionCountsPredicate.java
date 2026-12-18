// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.Iterator;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Predicate;

public interface CollectionCountsPredicate<T, P extends Predicate<T>> extends Predicate<Iterable<T>>
{
    List<Entry<T, P>> unpack();
    
    default <T, P extends Predicate<T>> Codec<CollectionCountsPredicate<T, P>> codec(final Codec<P> testCodec) {
        return Entry.codec(testCodec).listOf().xmap((Function<? super List<Entry<Object, P>>, ? extends CollectionCountsPredicate<T, P>>)CollectionCountsPredicate::of, (Function<? super CollectionCountsPredicate<T, P>, ? extends List<Entry<Object, P>>>)CollectionCountsPredicate::unpack);
    }
    
    @SafeVarargs
    default <T, P extends Predicate<T>> CollectionCountsPredicate<T, P> of(final Entry<T, P>... entries) {
        return of((List<Entry<T, P>>)List.of((Entry<T, P>[])entries));
    }
    
    default <T, P extends Predicate<T>> CollectionCountsPredicate<T, P> of(final List<Entry<T, P>> entries) {
        return switch (entries.size()) {
            case 0 -> new Zero<T, P>();
            case 1 -> new Single<T, P>((Entry<Object, Predicate>)entries.getFirst());
            default -> new Multiple<T, P>((List<Entry<Object, Predicate>>)entries);
        };
    }
    
    record Entry<T, P extends Predicate<T>>(P test, MinMaxBounds.Ints count) {
        public static <T, P extends Predicate<T>> Codec<Entry<T, P>> codec(final Codec<P> testCodec) {
            return RecordCodecBuilder.create(instance -> instance.group(testCodec.fieldOf("test").forGetter(Entry::test), MinMaxBounds.Ints.CODEC.fieldOf("count").forGetter(Entry::count)).apply(instance, Entry::new));
        }
        
        public boolean test(final Iterable<T> collection) {
            int i = 0;
            for (final T object : collection) {
                if (this.test.test(object)) {
                    ++i;
                }
            }
            return this.count.matches(i);
        }
    }
    
    record Multiple<T, P extends Predicate<T>>(List<Entry<T, P>> entries) implements CollectionCountsPredicate<T, P> {
        @Override
        public boolean test(final Iterable<T> collection) {
            for (final Entry<T, P> entry : this.entries) {
                if (!entry.test(collection)) {
                    return false;
                }
            }
            return true;
        }
        
        @Override
        public List<Entry<T, P>> unpack() {
            return this.entries;
        }
    }
    
    record Single<T, P extends Predicate<T>>(Entry<T, P> entry) implements CollectionCountsPredicate<T, P> {
        @Override
        public boolean test(final Iterable<T> collection) {
            return this.entry.test(collection);
        }
        
        @Override
        public List<Entry<T, P>> unpack() {
            return List.of(this.entry);
        }
    }
    
    public static class Zero<T, P extends Predicate<T>> implements CollectionCountsPredicate<T, P>
    {
        @Override
        public boolean test(final Iterable<T> collection) {
            return true;
        }
        
        @Override
        public List<Entry<T, P>> unpack() {
            return List.of();
        }
    }
}
