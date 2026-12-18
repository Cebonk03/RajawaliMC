/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.legacy.combat;

import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.OptionalDouble;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class LegacyDamageMapping {
    private static final Reference2DoubleMap<Item> LEGACY_ITEM_DAMAGE_MAP = new Reference2DoubleOpenHashMap<Item>();
    private static transient /* synthetic */ String XmwAClvMlA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static OptionalDouble itemAttackDamage(Item item) {
        double result = LEGACY_ITEM_DAMAGE_MAP.getDouble(item);
        return result == Double.MIN_VALUE ? OptionalDouble.empty() : OptionalDouble.of(result);
    }

    private LegacyDamageMapping() {
    }

    static {
        LEGACY_ITEM_DAMAGE_MAP.defaultReturnValue(Double.MIN_VALUE);
        LEGACY_ITEM_DAMAGE_MAP.put(Items.WOODEN_AXE, 3.0);
        LEGACY_ITEM_DAMAGE_MAP.put(Items.GOLDEN_AXE, 3.0);
        LEGACY_ITEM_DAMAGE_MAP.put(Items.STONE_AXE, 4.0);
        LEGACY_ITEM_DAMAGE_MAP.put(Items.IRON_AXE, 5.0);
        LEGACY_ITEM_DAMAGE_MAP.put(Items.DIAMOND_AXE, 6.0);
        LEGACY_ITEM_DAMAGE_MAP.put(Items.NETHERITE_AXE, 7.0);
        Reference2ObjectArrayMap<TagKey<Item>, ItemDamageRemapper> remapUsingItemTags = new Reference2ObjectArrayMap<TagKey<Item>, ItemDamageRemapper>();
        remapUsingItemTags.put(ItemTags.SWORDS, (item, attack) -> 1.0);
        remapUsingItemTags.put(ItemTags.PICKAXES, (item, attack) -> 1.0);
        remapUsingItemTags.put(ItemTags.SHOVELS, (item, attack) -> -0.5);
        remapUsingItemTags.put(ItemTags.HOES, (item, attack) -> -attack);
        for (Item item2 : BuiltInRegistries.ITEM) {
            ItemAttributeModifiers modifiers = item2.components().get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (modifiers == null || LEGACY_ITEM_DAMAGE_MAP.containsKey(item2)) continue;
            Holder.Reference<Item> itemHolder = item2.builtInRegistryHolder();
            assert (itemHolder.is(ItemTags.AXES)) : "missing axe mapping";
            double attackDamage = modifiers.modifiers().stream().filter(e -> e.attribute().is(Attributes.ATTACK_DAMAGE)).mapToDouble(e -> e.modifier().amount()).sum();
            if (!(attackDamage > 0.0)) continue;
            double adjustment = 0.0;
            for (TagKey key : remapUsingItemTags.keySet()) {
                if (!itemHolder.is(key)) continue;
                ItemDamageRemapper remapper = (ItemDamageRemapper)remapUsingItemTags.get(key);
                adjustment = remapper.apply(item2, attackDamage);
            }
            LEGACY_ITEM_DAMAGE_MAP.put(item2, attackDamage + adjustment);
        }
    }

    private static interface ItemDamageRemapper {
        public double apply(Item var1, double var2);
    }
}

