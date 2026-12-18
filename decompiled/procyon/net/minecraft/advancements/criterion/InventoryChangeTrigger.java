// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.advancements.CriteriaTriggers;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.advancements.Criterion;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class InventoryChangeTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final Inventory inventory, final ItemStack stack) {
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        for (int i4 = 0; i4 < inventory.getContainerSize(); ++i4) {
            final ItemStack item = inventory.getItem(i4);
            if (item.isEmpty()) {
                ++i2;
            }
            else {
                ++i3;
                if (item.getCount() >= item.getMaxStackSize()) {
                    ++i;
                }
            }
        }
        this.trigger(player, inventory, stack, i, i2, i3);
    }
    
    private void trigger(final ServerPlayer player, final Inventory inventory, final ItemStack stack, final int full, final int empty, final int occupied) {
        this.trigger(player, instance -> instance.matches(inventory, stack, full, empty, occupied));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Slots slots, List<ItemPredicate> items) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> hasItems(final ItemPredicate.Builder... items) {
            return hasItems((ItemPredicate[])Stream.of(items).map((Function<? super ItemPredicate.Builder, ?>)ItemPredicate.Builder::build).toArray(ItemPredicate[]::new));
        }
        
        public static Criterion<TriggerInstance> hasItems(final ItemPredicate... items) {
            return CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new TriggerInstance(Optional.empty(), Slots.ANY, List.of(items)));
        }
        
        public static Criterion<TriggerInstance> hasItems(final ItemLike... items) {
            final ItemPredicate[] itemPredicates = new ItemPredicate[items.length];
            for (int i = 0; i < items.length; ++i) {
                itemPredicates[i] = new ItemPredicate((Optional<HolderSet<Item>>)Optional.of(HolderSet.direct(items[i].asItem().builtInRegistryHolder())), MinMaxBounds.Ints.ANY, DataComponentMatchers.ANY);
            }
            return hasItems(itemPredicates);
        }
        
        public boolean matches(final Inventory inventory, final ItemStack stack, final int full, final int empty, final int occupied) {
            if (!this.slots.matches(full, empty, occupied)) {
                return false;
            }
            if (this.items.isEmpty()) {
                return true;
            }
            if (this.items.size() != 1) {
                final List<ItemPredicate> list = new ObjectArrayList<ItemPredicate>(this.items);
                for (int containerSize = inventory.getContainerSize(), i = 0; i < containerSize; ++i) {
                    if (list.isEmpty()) {
                        return true;
                    }
                    final ItemStack item = inventory.getItem(i);
                    if (!item.isEmpty()) {
                        list.removeIf(item1 -> item1.test(item));
                    }
                }
                return list.isEmpty();
            }
            return !stack.isEmpty() && this.items.get(0).test(stack);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), Slots.CODEC.optionalFieldOf("slots", Slots.ANY).forGetter(TriggerInstance::slots), ItemPredicate.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(TriggerInstance::items)).apply(instance, TriggerInstance::new));
        }
        
        record Slots(MinMaxBounds.Ints occupied, MinMaxBounds.Ints full, MinMaxBounds.Ints empty) {
            public static final Codec<Slots> CODEC;
            public static final Slots ANY;
            
            public boolean matches(final int full, final int empty, final int occupied) {
                return this.full.matches(full) && this.empty.matches(empty) && this.occupied.matches(occupied);
            }
            
            static {
                CODEC = RecordCodecBuilder.create(instance -> instance.group(MinMaxBounds.Ints.CODEC.optionalFieldOf("occupied", MinMaxBounds.Ints.ANY).forGetter(Slots::occupied), MinMaxBounds.Ints.CODEC.optionalFieldOf("full", MinMaxBounds.Ints.ANY).forGetter(Slots::full), MinMaxBounds.Ints.CODEC.optionalFieldOf("empty", MinMaxBounds.Ints.ANY).forGetter(Slots::empty)).apply(instance, Slots::new));
                ANY = new Slots(MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY);
            }
        }
    }
}
