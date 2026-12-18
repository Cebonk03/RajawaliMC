// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.HolderGetter;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentGetter;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderSet;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;

record ItemPredicate(Optional<HolderSet<Item>> items, MinMaxBounds.Ints count, DataComponentMatchers components) implements Predicate<ItemStack> {
    public static final Codec<ItemPredicate> CODEC;
    
    @Override
    public boolean test(final ItemStack stack) {
        return (!this.items.isPresent() || stack.is(this.items.get())) && this.count.matches(stack.getCount()) && this.components.test(stack);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ITEM).optionalFieldOf("items").forGetter(ItemPredicate::items), MinMaxBounds.Ints.CODEC.optionalFieldOf("count", MinMaxBounds.Ints.ANY).forGetter(ItemPredicate::count), DataComponentMatchers.CODEC.forGetter(ItemPredicate::components)).apply(instance, ItemPredicate::new));
    }
    
    public static class Builder
    {
        private Optional<HolderSet<Item>> items;
        private MinMaxBounds.Ints count;
        private DataComponentMatchers components;
        
        public Builder() {
            this.items = Optional.empty();
            this.count = MinMaxBounds.Ints.ANY;
            this.components = DataComponentMatchers.ANY;
        }
        
        public static Builder item() {
            return new Builder();
        }
        
        public Builder of(final HolderGetter<Item> itemRegistry, final ItemLike... items) {
            this.items = (Optional<HolderSet<Item>>)Optional.of(HolderSet.direct(item -> item.asItem().builtInRegistryHolder(), items));
            return this;
        }
        
        public Builder of(final HolderGetter<Item> itemRegistry, final TagKey<Item> tag) {
            this.items = (Optional<HolderSet<Item>>)Optional.of(itemRegistry.getOrThrow(tag));
            return this;
        }
        
        public Builder withCount(final MinMaxBounds.Ints count) {
            this.count = count;
            return this;
        }
        
        public Builder withComponents(final DataComponentMatchers components) {
            this.components = components;
            return this;
        }
        
        public ItemPredicate build() {
            return new ItemPredicate(this.items, this.count, this.components);
        }
    }
}
