// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.loot.packs;

import com.google.common.collect.Maps;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.DyeColor;
import java.util.Map;

public interface LootData
{
    public static final Map<DyeColor, ItemLike> WOOL_ITEM_BY_DYE = Maps.newEnumMap(Map.ofEntries(Map.entry(DyeColor.WHITE, Blocks.WHITE_WOOL), Map.entry(DyeColor.ORANGE, Blocks.ORANGE_WOOL), Map.entry(DyeColor.MAGENTA, Blocks.MAGENTA_WOOL), Map.entry(DyeColor.LIGHT_BLUE, Blocks.LIGHT_BLUE_WOOL), Map.entry(DyeColor.YELLOW, Blocks.YELLOW_WOOL), Map.entry(DyeColor.LIME, Blocks.LIME_WOOL), Map.entry(DyeColor.PINK, Blocks.PINK_WOOL), Map.entry(DyeColor.GRAY, Blocks.GRAY_WOOL), Map.entry(DyeColor.LIGHT_GRAY, Blocks.LIGHT_GRAY_WOOL), Map.entry(DyeColor.CYAN, Blocks.CYAN_WOOL), Map.entry(DyeColor.PURPLE, Blocks.PURPLE_WOOL), Map.entry(DyeColor.BLUE, Blocks.BLUE_WOOL), Map.entry(DyeColor.BROWN, Blocks.BROWN_WOOL), Map.entry(DyeColor.GREEN, Blocks.GREEN_WOOL), Map.entry(DyeColor.RED, Blocks.RED_WOOL), Map.entry(DyeColor.BLACK, Blocks.BLACK_WOOL)));
}
