// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Predicate;

public interface CollectionContentsPredicate<T, P extends Predicate<T>> extends Predicate<Iterable<T>>
{
    List<P> unpack();
    
    default <T, P extends Predicate<T>> Codec<CollectionContentsPredicate<T, P>> codec(final Codec<P> testCodec) {
        return testCodec.listOf().xmap((Function<? super List<P>, ? extends CollectionContentsPredicate<T, P>>)CollectionContentsPredicate::of, (Function<? super CollectionContentsPredicate<T, P>, ? extends List<P>>)CollectionContentsPredicate::unpack);
    }
    
    @SafeVarargs
    default <T, P extends Predicate<T>> CollectionContentsPredicate<T, P> of(final P... tests) {
        return of((List<P>)List.of((P[])tests));
    }
    
    default <T, P extends Predicate<T>> CollectionContentsPredicate<T, P> of(final List<P> tests) {
        return switch (tests.size()) {
            case 0 -> new Zero<T, P>();
            case 1 -> new Single<T, P>(tests.getFirst());
            default -> new Multiple<T, P>((List<Predicate>)tests);
        };
    }
    
    record Multiple<T, P extends Predicate<T>>(List<P> tests) implements CollectionContentsPredicate<T, P> {
        @Override
        public boolean test(final Iterable<T> contents) {
            final List<Predicate<T>> list = new ArrayList<Predicate<T>>(this.tests);
            for (final T object : contents) {
                list.removeIf(predicate -> predicate.test(object));
                if (list.isEmpty()) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public List<P> unpack() {
            return this.tests;
        }
    }
    
    record Single<T, P extends Predicate<T>>(P test) implements CollectionContentsPredicate<T, P> {
        @Override
        public boolean test(final Iterable<T> contents) {
            for (final T object : contents) {
                if (this.test.test(object)) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public List<P> unpack() {
            return List.of(this.test);
        }
    }
    
    public static class Zero<T, P extends Predicate<T>> implements CollectionContentsPredicate<T, P>
    {
        @Override
        public boolean test(final Iterable<T> contents) {
            return true;
        }
        
        @Override
        public List<P> unpack() {
            return List.of();
        }
    }
}
