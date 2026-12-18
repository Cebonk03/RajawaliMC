// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import java.util.List;
import java.util.Collection;
import net.minecraft.world.entity.SlotAccess;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import java.util.stream.Stream;

public interface SlotCollection
{
    public static final SlotCollection EMPTY = Stream::empty;
    
    Stream<ItemStack> itemCopies();
    
    default SlotCollection filter(final Predicate<ItemStack> filter) {
        return new Filtered(this, filter);
    }
    
    default SlotCollection flatMap(final Function<ItemStack, ? extends SlotCollection> mapper) {
        return new FlatMapped(this, mapper);
    }
    
    default SlotCollection limit(final int limit) {
        return new Limited(this, limit);
    }
    
    default SlotCollection of(final SlotAccess access) {
        return () -> Stream.of(access.get().copy());
    }
    
    default SlotCollection of(final Collection<? extends SlotAccess> slots) {
        return switch (slots.size()) {
            case 0 -> SlotCollection.EMPTY;
            case 1 -> of((SlotAccess)slots.iterator().next());
            default -> () -> slots.stream().map((Function<? super Object, ?>)SlotAccess::get).map((Function<? super Object, ? extends ItemStack>)ItemStack::copy);
        };
    }
    
    default SlotCollection concat(final SlotCollection slots1, final SlotCollection slots2) {
        return () -> Stream.concat((Stream<? extends ItemStack>)slots1.itemCopies(), (Stream<? extends ItemStack>)slots2.itemCopies());
    }
    
    default SlotCollection concat(final List<? extends SlotCollection> slots) {
        return switch (slots.size()) {
            case 0 -> SlotCollection.EMPTY;
            case 1 -> (SlotCollection)slots.getFirst();
            case 2 -> concat((SlotCollection)slots.get(0), (SlotCollection)slots.get(1));
            default -> () -> slots.stream().flatMap(SlotCollection::itemCopies);
        };
    }
    
    record Filtered(SlotCollection slots, Predicate<ItemStack> filter) implements SlotCollection {
        @Override
        public Stream<ItemStack> itemCopies() {
            return this.slots.itemCopies().filter(this.filter);
        }
        
        @Override
        public SlotCollection filter(final Predicate<ItemStack> filter) {
            return new Filtered(this.slots, this.filter.and(filter));
        }
    }
    
    record FlatMapped(SlotCollection slots, Function<ItemStack, ? extends SlotCollection> mapper) implements SlotCollection {
        @Override
        public Stream<ItemStack> itemCopies() {
            return this.slots.itemCopies().map((Function<? super ItemStack, ?>)this.mapper).flatMap((Function<? super Object, ? extends Stream<? extends ItemStack>>)SlotCollection::itemCopies);
        }
    }
    
    record Limited(SlotCollection slots, int limit) implements SlotCollection {
        @Override
        public Stream<ItemStack> itemCopies() {
            return this.slots.itemCopies().limit(this.limit);
        }
        
        @Override
        public SlotCollection limit(final int limit) {
            return new Limited(this.slots, Math.min(this.limit, limit));
        }
    }
}
