// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.core.component.DataComponents;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.Level;

public class FireworkStarFadeRecipe extends CustomRecipe
{
    private static final Ingredient STAR_INGREDIENT;
    
    public FireworkStarFadeRecipe(final CraftingBookCategory category) {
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
                if (item.getItem() instanceof DyeItem) {
                    flag = true;
                }
                else {
                    if (!FireworkStarFadeRecipe.STAR_INGREDIENT.test(item)) {
                        return false;
                    }
                    if (flag2) {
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
        final IntList list = new IntArrayList();
        ItemStack itemStack = null;
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            final Item item2 = item.getItem();
            if (item2 instanceof final DyeItem dyeItem) {
                list.add(dyeItem.getDyeColor().getFireworkColor());
            }
            else if (FireworkStarFadeRecipe.STAR_INGREDIENT.test(item)) {
                itemStack = item.copyWithCount(1);
            }
        }
        if (itemStack != null && !list.isEmpty()) {
            itemStack.update(DataComponents.FIREWORK_EXPLOSION, FireworkExplosion.DEFAULT, list, FireworkExplosion::withFadeColors);
            return itemStack;
        }
        return ItemStack.EMPTY;
    }
    
    @Override
    public RecipeSerializer<FireworkStarFadeRecipe> getSerializer() {
        return RecipeSerializer.FIREWORK_STAR_FADE;
    }
    
    static {
        STAR_INGREDIENT = Ingredient.of(Items.FIREWORK_STAR);
    }
}
