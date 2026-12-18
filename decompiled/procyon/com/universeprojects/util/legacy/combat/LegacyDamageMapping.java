// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.legacy.combat;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.Holder;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.item.Items;
import it.unimi.dsi.fastutil.objects.Reference2DoubleOpenHashMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import java.util.OptionalDouble;
import net.minecraft.world.item.Item;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;

public final class LegacyDamageMapping
{
    private static final Reference2DoubleMap<Item> LEGACY_ITEM_DAMAGE_MAP;
    
    public static OptionalDouble itemAttackDamage(final Item item) {
        final double result = LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.getDouble((Object)item);
        return (result == Double.MIN_VALUE) ? OptionalDouble.empty() : OptionalDouble.of(result);
    }
    
    private LegacyDamageMapping() {
    }
    
    static {
        (LEGACY_ITEM_DAMAGE_MAP = (Reference2DoubleMap)new Reference2DoubleOpenHashMap()).defaultReturnValue(Double.MIN_VALUE);
        LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.put((Object)Items.WOODEN_AXE, 3.0);
        LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.put((Object)Items.GOLDEN_AXE, 3.0);
        LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.put((Object)Items.STONE_AXE, 4.0);
        LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.put((Object)Items.IRON_AXE, 5.0);
        LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.put((Object)Items.DIAMOND_AXE, 6.0);
        LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.put((Object)Items.NETHERITE_AXE, 7.0);
        final Reference2ObjectMap<TagKey<Item>, ItemDamageRemapper> remapUsingItemTags = new Reference2ObjectArrayMap<TagKey<Item>, ItemDamageRemapper>();
        remapUsingItemTags.put(ItemTags.SWORDS, (item, attack) -> 1.0);
        remapUsingItemTags.put(ItemTags.PICKAXES, (item, attack) -> 1.0);
        remapUsingItemTags.put(ItemTags.SHOVELS, (item, attack) -> -0.5);
        remapUsingItemTags.put(ItemTags.HOES, (item, attack) -> -attack);
        for (final Item item : BuiltInRegistries.ITEM) {
            final ItemAttributeModifiers modifiers = item.components().get((DataComponentType<? extends ItemAttributeModifiers>)DataComponents.ATTRIBUTE_MODIFIERS);
            if (modifiers != null) {
                if (LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.containsKey((Object)item)) {
                    continue;
                }
                final Holder.Reference<Item> itemHolder = item.builtInRegistryHolder();
                assert itemHolder.is(ItemTags.AXES) : "missing axe mapping";
                final double attackDamage = modifiers.modifiers().stream().filter(e -> e.attribute().is(Attributes.ATTACK_DAMAGE)).mapToDouble(e -> e.modifier().amount()).sum();
                if (attackDamage <= 0.0) {
                    continue;
                }
                double adjustment = 0.0;
                for (final TagKey<Item> key : remapUsingItemTags.keySet()) {
                    if (itemHolder.is(key)) {
                        final ItemDamageRemapper remapper = remapUsingItemTags.get(key);
                        adjustment = remapper.apply(item, attackDamage);
                    }
                }
                LegacyDamageMapping.LEGACY_ITEM_DAMAGE_MAP.put((Object)item, attackDamage + adjustment);
            }
        }
    }
    
    private interface ItemDamageRemapper
    {
        double apply(final Item p0, final double p1);
    }
}
