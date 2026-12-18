// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.level.Level;

public class BannerDuplicateRecipe extends CustomRecipe
{
    public BannerDuplicateRecipe(final CraftingBookCategory category) {
        super(category);
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() != 2) {
            return false;
        }
        DyeColor dyeColor = null;
        boolean flag = false;
        boolean flag2 = false;
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                final Item item2 = item.getItem();
                if (!(item2 instanceof BannerItem)) {
                    return false;
                }
                final BannerItem bannerItem = (BannerItem)item2;
                if (dyeColor == null) {
                    dyeColor = bannerItem.getColor();
                }
                else if (dyeColor != bannerItem.getColor()) {
                    return false;
                }
                final int size = item.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().size();
                if (size > 6) {
                    return false;
                }
                if (size > 0) {
                    if (flag2) {
                        return false;
                    }
                    flag2 = true;
                }
                else {
                    if (flag) {
                        return false;
                    }
                    flag = true;
                }
            }
        }
        return flag2 && flag;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                final int size = item.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().size();
                if (size > 0 && size <= 6) {
                    return item.copyWithCount(1);
                }
            }
        }
        return ItemStack.EMPTY;
    }
    
    @Override
    public NonNullList<ItemStack> getRemainingItems(final CraftingInput input) {
        final NonNullList<ItemStack> list = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < list.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                final ItemStack craftingRemainder = item.getItem().getCraftingRemainder();
                if (!craftingRemainder.isEmpty()) {
                    list.set(i, craftingRemainder);
                }
                else if (!item.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().isEmpty()) {
                    list.set(i, item.copyWithCount(1));
                }
            }
        }
        return list;
    }
    
    @Override
    public RecipeSerializer<BannerDuplicateRecipe> getSerializer() {
        return RecipeSerializer.BANNER_DUPLICATE;
    }
}
