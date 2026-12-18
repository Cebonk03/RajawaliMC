// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.variant;

import java.util.function.Predicate;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import java.util.Iterator;
import java.util.Comparator;
import java.util.function.Supplier;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.List;

public interface PriorityProvider<Context, Condition extends SelectorCondition<Context>>
{
    List<Selector<Context, Condition>> selectors();
    
    default <C, T> Stream<T> select(final Stream<T> elements, final Function<T, PriorityProvider<C, ?>> entryGetter, final C context) {
        final List<UnpackedEntry<C, T>> list = new ArrayList<UnpackedEntry<C, T>>();
        elements.forEach(object -> {
            final PriorityProvider<Object, ?> priorityProvider = entryGetter.apply(object);
            priorityProvider.selectors().iterator();
            final Iterator iterator2;
            while (iterator2.hasNext()) {
                final Selector<Object, ?> selector = iterator2.next();
                list.add(new UnpackedEntry(object, selector.priority(), DataFixUtils.orElseGet((Optional<? extends SelectorCondition<Object>>)selector.condition(), (Supplier<? extends SelectorCondition<Object>>)SelectorCondition::alwaysTrue)));
            }
            return;
        });
        list.sort(UnpackedEntry.HIGHEST_PRIORITY_FIRST);
        final Iterator<UnpackedEntry<C, T>> iterator = list.iterator();
        int i = Integer.MIN_VALUE;
        while (iterator.hasNext()) {
            final UnpackedEntry<C, T> unpackedEntry = iterator.next();
            if (unpackedEntry.priority < i) {
                iterator.remove();
            }
            else if (unpackedEntry.condition.test(context)) {
                i = unpackedEntry.priority;
            }
            else {
                iterator.remove();
            }
        }
        return list.stream().map((Function<? super Object, ? extends T>)UnpackedEntry::entry);
    }
    
    default <C, T> Optional<T> pick(final Stream<T> elements, final Function<T, PriorityProvider<C, ?>> entryGetter, final RandomSource random, final C context) {
        final List<T> list = select(elements, entryGetter, context).toList();
        return Util.getRandomSafe(list, random);
    }
    
    default <Context, Condition extends SelectorCondition<Context>> List<Selector<Context, Condition>> single(final Condition condition, final int priority) {
        return List.of(new Selector<Context, Condition>(condition, priority));
    }
    
    default <Context, Condition extends SelectorCondition<Context>> List<Selector<Context, Condition>> alwaysTrue(final int priority) {
        return List.of(new Selector<Context, Condition>(Optional.empty(), priority));
    }
    
    record Selector<Context, Condition extends SelectorCondition<Context>>(Optional<Condition> condition, int priority) {
        public Selector(final Condition condition, final int priority) {
            this(Optional.of(condition), priority);
        }
        
        public Selector(final int priority) {
            this(Optional.empty(), priority);
        }
        
        public static <Context, Condition extends SelectorCondition<Context>> Codec<Selector<Context, Condition>> codec(final Codec<Condition> conditionCodec) {
            return RecordCodecBuilder.create(instance -> instance.group(conditionCodec.optionalFieldOf("condition").forGetter(Selector::condition), Codec.INT.fieldOf("priority").forGetter(Selector::priority)).apply(instance, Selector::new));
        }
    }
    
    @FunctionalInterface
    public interface SelectorCondition<C> extends Predicate<C>
    {
        default <C> SelectorCondition<C> alwaysTrue() {
            return object -> true;
        }
    }
    
    record UnpackedEntry<C, T>(T entry, int priority, SelectorCondition<C> condition) {
        public static final Comparator<UnpackedEntry<?, ?>> HIGHEST_PRIORITY_FIRST;
        
        static {
            HIGHEST_PRIORITY_FIRST = Comparator.comparingInt(UnpackedEntry::priority).reversed();
        }
    }
}
