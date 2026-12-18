// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;

public class MapCloningRecipe extends CustomRecipe
{
    public MapCloningRecipe(final CraftingBookCategory category) {
        super(category);
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean flag = false;
        boolean flag2 = false;
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                if (item.has(DataComponents.MAP_ID)) {
                    if (flag2) {
                        return false;
                    }
                    flag2 = true;
                }
                else {
                    if (!item.is(Items.MAP)) {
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
        int i = 0;
        ItemStack itemStack = ItemStack.EMPTY;
        for (int i2 = 0; i2 < input.size(); ++i2) {
            final ItemStack item = input.getItem(i2);
            if (!item.isEmpty()) {
                if (item.has(DataComponents.MAP_ID)) {
                    if (!itemStack.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                    itemStack = item;
                }
                else {
                    if (!item.is(Items.MAP)) {
                        return ItemStack.EMPTY;
                    }
                    ++i;
                }
            }
        }
        return (!itemStack.isEmpty() && i >= 1) ? itemStack.copyWithCount(i + 1) : ItemStack.EMPTY;
    }
    
    @Override
    public RecipeSerializer<MapCloningRecipe> getSerializer() {
        return RecipeSerializer.MAP_CLONING;
    }
}
