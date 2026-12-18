// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ItemLike;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.List;
import net.minecraft.world.item.component.SuspiciousStewEffects;

public interface SuspiciousEffectHolder
{
    SuspiciousStewEffects getSuspiciousEffects();
    
    default List<SuspiciousEffectHolder> getAllEffectHolders() {
        return BuiltInRegistries.ITEM.stream().map((Function<? super Object, ?>)SuspiciousEffectHolder::tryGet).filter(Objects::nonNull).collect((Collector<? super Object, ?, List<SuspiciousEffectHolder>>)Collectors.toList());
    }
    
    default SuspiciousEffectHolder tryGet(final ItemLike item) {
        final Item item2 = item.asItem();
        if (item2 instanceof final BlockItem blockItem) {
            final Block block = blockItem.getBlock();
            if (block instanceof final SuspiciousEffectHolder suspiciousEffectHolder) {
                return suspiciousEffectHolder;
            }
        }
        final Item item3 = item.asItem();
        SuspiciousEffectHolder suspiciousEffectHolder3;
        if (item3 instanceof final SuspiciousEffectHolder suspiciousEffectHolder4) {
            final SuspiciousEffectHolder suspiciousEffectHolder2 = suspiciousEffectHolder3 = suspiciousEffectHolder4;
        }
        else {
            suspiciousEffectHolder3 = null;
        }
        return suspiciousEffectHolder3;
    }
}
