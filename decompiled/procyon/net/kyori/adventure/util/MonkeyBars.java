// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.util;

import java.util.Iterator;
import java.util.Objects;
import java.util.function.Function;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class MonkeyBars
{
    private MonkeyBars() {
    }
    
    @SafeVarargs
    @NotNull
    public static <E extends Enum<E>> Set<E> enumSet(final Class<E> type, final E... constants) {
        final Set<E> set = EnumSet.noneOf(type);
        Collections.addAll(set, constants);
        return Collections.unmodifiableSet((Set<? extends E>)set);
    }
    
    @NotNull
    public static <T> List<T> addOne(@NotNull final List<T> oldList, final T newElement) {
        if (oldList.isEmpty()) {
            return Collections.singletonList(newElement);
        }
        final List<T> newList = new ArrayList<T>(oldList.size() + 1);
        newList.addAll((Collection<? extends T>)oldList);
        newList.add(newElement);
        return Collections.unmodifiableList((List<? extends T>)newList);
    }
    
    @SafeVarargs
    @NotNull
    public static <I, O> List<O> nonEmptyArrayToList(@NotNull final Function<I, O> mapper, @NotNull final I first, @NotNull final I... others) {
        final List<O> ret = new ArrayList<O>(others.length + 1);
        ret.add(mapper.apply(first));
        for (final I other : others) {
            ret.add(Objects.requireNonNull(mapper.apply(Objects.requireNonNull(other, "source[?]")), "mapper(source[?])"));
        }
        return Collections.unmodifiableList((List<? extends O>)ret);
    }
    
    @NotNull
    public static <I, O> List<O> toUnmodifiableList(@NotNull final Function<I, O> mapper, @NotNull final Iterable<? extends I> source) {
        final ArrayList<O> ret = (source instanceof Collection) ? new ArrayList<O>(((Collection)source).size()) : new ArrayList<O>();
        for (final I el : source) {
            ret.add(Objects.requireNonNull(mapper.apply(Objects.requireNonNull(el, "source[?]")), "mapper(source[?])"));
        }
        return Collections.unmodifiableList((List<? extends O>)ret);
    }
}
