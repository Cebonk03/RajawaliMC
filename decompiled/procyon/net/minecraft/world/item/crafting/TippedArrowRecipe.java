// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class TippedArrowRecipe extends CustomRecipe
{
    public TippedArrowRecipe(final CraftingBookCategory category) {
        super(category);
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.width() == 3 && input.height() == 3 && input.ingredientCount() == 9) {
            for (int i = 0; i < input.height(); ++i) {
                for (int i2 = 0; i2 < input.width(); ++i2) {
                    final ItemStack item = input.getItem(i2, i);
                    if (item.isEmpty()) {
                        return false;
                    }
                    if (i2 == 1 && i == 1) {
                        if (!item.is(Items.LINGERING_POTION)) {
                            return false;
                        }
                    }
                    else if (!item.is(Items.ARROW)) {
                        return false;
                    }
                }
            }
            return true;
        }
        return false;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        final ItemStack item = input.getItem(1, 1);
        if (!item.is(Items.LINGERING_POTION)) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack = new ItemStack(Items.TIPPED_ARROW, 8);
        itemStack.set(DataComponents.POTION_CONTENTS, (PotionContents)item.get((DataComponentType<? extends T>)DataComponents.POTION_CONTENTS));
        return itemStack;
    }
    
    @Override
    public RecipeSerializer<TippedArrowRecipe> getSerializer() {
        return RecipeSerializer.TIPPED_ARROW;
    }
}
