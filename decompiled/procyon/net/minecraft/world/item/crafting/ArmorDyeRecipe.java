// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.item.Item;
import java.util.List;
import net.minecraft.world.item.component.DyedItemColor;
import java.util.ArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;

public class ArmorDyeRecipe extends CustomRecipe
{
    public ArmorDyeRecipe(final CraftingBookCategory category) {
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
                if (item.is(ItemTags.DYEABLE)) {
                    if (flag) {
                        return false;
                    }
                    flag = true;
                }
                else {
                    if (!(item.getItem() instanceof DyeItem)) {
                        return false;
                    }
                    flag2 = true;
                }
            }
        }
        return flag2 && flag;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        final List<DyeItem> list = new ArrayList<DyeItem>();
        ItemStack itemStack = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                if (item.is(ItemTags.DYEABLE)) {
                    if (!itemStack.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                    itemStack = item.copy();
                }
                else {
                    final Item item2 = item.getItem();
                    if (!(item2 instanceof DyeItem)) {
                        return ItemStack.EMPTY;
                    }
                    final DyeItem dyeItem = (DyeItem)item2;
                    list.add(dyeItem);
                }
            }
        }
        return (!itemStack.isEmpty() && !list.isEmpty()) ? DyedItemColor.applyDyes(itemStack, list) : ItemStack.EMPTY;
    }
    
    @Override
    public RecipeSerializer<ArmorDyeRecipe> getSerializer() {
        return RecipeSerializer.ARMOR_DYE;
    }
}
