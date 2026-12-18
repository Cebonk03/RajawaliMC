// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.core.HolderSet;
import java.util.Iterator;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.HolderLookup;
import java.util.Collections;
import java.util.SequencedSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import it.unimi.dsi.fastutil.objects.Object2IntSortedMap;

public class FuelValues
{
    private final Object2IntSortedMap<Item> values;
    
    FuelValues(final Object2IntSortedMap<Item> values) {
        this.values = values;
    }
    
    public boolean isFuel(final ItemStack stack) {
        return this.values.containsKey(stack.getItem());
    }
    
    public SequencedSet<Item> fuelItems() {
        return Collections.unmodifiableSequencedSet((SequencedSet<? extends Item>)this.values.keySet());
    }
    
    public int burnDuration(final ItemStack stack) {
        return stack.isEmpty() ? 0 : this.values.getInt(stack.getItem());
    }
    
    public static FuelValues vanillaBurnTimes(final HolderLookup.Provider registries, final FeatureFlagSet enabledFeatures) {
        return vanillaBurnTimes(registries, enabledFeatures, 200);
    }
    
    public static FuelValues vanillaBurnTimes(final HolderLookup.Provider registries, final FeatureFlagSet enabledFeatures, final int smeltingTime) {
        return new Builder(registries, enabledFeatures).add(Items.LAVA_BUCKET, smeltingTime * 100).add(Blocks.COAL_BLOCK, smeltingTime * 8 * 10).add(Items.BLAZE_ROD, smeltingTime * 12).add(Items.COAL, smeltingTime * 8).add(Items.CHARCOAL, smeltingTime * 8).add(ItemTags.LOGS, smeltingTime * 3 / 2).add(ItemTags.BAMBOO_BLOCKS, smeltingTime * 3 / 2).add(ItemTags.PLANKS, smeltingTime * 3 / 2).add(Blocks.BAMBOO_MOSAIC, smeltingTime * 3 / 2).add(ItemTags.WOODEN_STAIRS, smeltingTime * 3 / 2).add(Blocks.BAMBOO_MOSAIC_STAIRS, smeltingTime * 3 / 2).add(ItemTags.WOODEN_SLABS, smeltingTime * 3 / 4).add(Blocks.BAMBOO_MOSAIC_SLAB, smeltingTime * 3 / 4).add(ItemTags.WOODEN_TRAPDOORS, smeltingTime * 3 / 2).add(ItemTags.WOODEN_PRESSURE_PLATES, smeltingTime * 3 / 2).add(ItemTags.WOODEN_SHELVES, smeltingTime * 3 / 2).add(ItemTags.WOODEN_FENCES, smeltingTime * 3 / 2).add(ItemTags.FENCE_GATES, smeltingTime * 3 / 2).add(Blocks.NOTE_BLOCK, smeltingTime * 3 / 2).add(Blocks.BOOKSHELF, smeltingTime * 3 / 2).add(Blocks.CHISELED_BOOKSHELF, smeltingTime * 3 / 2).add(Blocks.LECTERN, smeltingTime * 3 / 2).add(Blocks.JUKEBOX, smeltingTime * 3 / 2).add(Blocks.CHEST, smeltingTime * 3 / 2).add(Blocks.TRAPPED_CHEST, smeltingTime * 3 / 2).add(Blocks.CRAFTING_TABLE, smeltingTime * 3 / 2).add(Blocks.DAYLIGHT_DETECTOR, smeltingTime * 3 / 2).add(ItemTags.BANNERS, smeltingTime * 3 / 2).add(Items.BOW, smeltingTime * 3 / 2).add(Items.FISHING_ROD, smeltingTime * 3 / 2).add(Blocks.LADDER, smeltingTime * 3 / 2).add(ItemTags.SIGNS, smeltingTime).add(ItemTags.HANGING_SIGNS, smeltingTime * 4).add(Items.WOODEN_SHOVEL, smeltingTime).add(Items.WOODEN_SWORD, smeltingTime).add(Items.WOODEN_SPEAR, smeltingTime).add(Items.WOODEN_HOE, smeltingTime).add(Items.WOODEN_AXE, smeltingTime).add(Items.WOODEN_PICKAXE, smeltingTime).add(ItemTags.WOODEN_DOORS, smeltingTime).add(ItemTags.BOATS, smeltingTime * 6).add(ItemTags.WOOL, smeltingTime / 2).add(ItemTags.WOODEN_BUTTONS, smeltingTime / 2).add(Items.STICK, smeltingTime / 2).add(ItemTags.SAPLINGS, smeltingTime / 2).add(Items.BOWL, smeltingTime / 2).add(ItemTags.WOOL_CARPETS, 1 + smeltingTime / 3).add(Blocks.DRIED_KELP_BLOCK, 1 + smeltingTime * 20).add(Items.CROSSBOW, smeltingTime * 3 / 2).add(Blocks.BAMBOO, smeltingTime / 4).add(Blocks.DEAD_BUSH, smeltingTime / 2).add(Blocks.SHORT_DRY_GRASS, smeltingTime / 2).add(Blocks.TALL_DRY_GRASS, smeltingTime / 2).add(Blocks.SCAFFOLDING, smeltingTime / 4).add(Blocks.LOOM, smeltingTime * 3 / 2).add(Blocks.BARREL, smeltingTime * 3 / 2).add(Blocks.CARTOGRAPHY_TABLE, smeltingTime * 3 / 2).add(Blocks.FLETCHING_TABLE, smeltingTime * 3 / 2).add(Blocks.SMITHING_TABLE, smeltingTime * 3 / 2).add(Blocks.COMPOSTER, smeltingTime * 3 / 2).add(Blocks.AZALEA, smeltingTime / 2).add(Blocks.FLOWERING_AZALEA, smeltingTime / 2).add(Blocks.MANGROVE_ROOTS, smeltingTime * 3 / 2).add(Blocks.LEAF_LITTER, smeltingTime / 2).remove(ItemTags.NON_FLAMMABLE_WOOD).build();
    }
    
    public static class Builder
    {
        private final HolderLookup<Item> items;
        private final FeatureFlagSet enabledFeatures;
        private final Object2IntSortedMap<Item> values;
        
        public Builder(final HolderLookup.Provider registries, final FeatureFlagSet enabledFeatures) {
            this.values = new Object2IntLinkedOpenHashMap<Item>();
            this.items = (HolderLookup<Item>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ITEM);
            this.enabledFeatures = enabledFeatures;
        }
        
        public FuelValues build() {
            return new FuelValues(this.values);
        }
        
        public Builder remove(final TagKey<Item> tag) {
            this.values.keySet().removeIf(item -> item.builtInRegistryHolder().is(tag));
            return this;
        }
        
        public Builder add(final TagKey<Item> tag, final int value) {
            this.items.get(tag).ifPresent(named -> {
                named.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final Holder<Item> holder = iterator.next();
                    this.putInternal(value, holder.value());
                }
                return;
            });
            return this;
        }
        
        public Builder add(final ItemLike item, final int value) {
            final Item item2 = item.asItem();
            this.putInternal(value, item2);
            return this;
        }
        
        private void putInternal(final int value, final Item item) {
            if (item.isEnabled(this.enabledFeatures)) {
                this.values.put(item, value);
            }
        }
    }
}
