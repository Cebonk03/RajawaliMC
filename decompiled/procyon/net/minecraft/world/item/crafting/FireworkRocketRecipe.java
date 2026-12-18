// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import java.util.List;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.FireworkExplosion;
import java.util.ArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FireworkRocketRecipe extends CustomRecipe
{
    private static final Ingredient PAPER_INGREDIENT;
    private static final Ingredient GUNPOWDER_INGREDIENT;
    private static final Ingredient STAR_INGREDIENT;
    
    public FireworkRocketRecipe(final CraftingBookCategory category) {
        super(category);
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean flag = false;
        int i = 0;
        for (int i2 = 0; i2 < input.size(); ++i2) {
            final ItemStack item = input.getItem(i2);
            if (!item.isEmpty()) {
                if (FireworkRocketRecipe.PAPER_INGREDIENT.test(item)) {
                    if (flag) {
                        return false;
                    }
                    flag = true;
                }
                else if (FireworkRocketRecipe.GUNPOWDER_INGREDIENT.test(item)) {
                    if (++i > 3) {
                        return false;
                    }
                }
                else if (!FireworkRocketRecipe.STAR_INGREDIENT.test(item)) {
                    return false;
                }
            }
        }
        return flag && i >= 1;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        final List<FireworkExplosion> list = new ArrayList<FireworkExplosion>();
        int i = 0;
        for (int i2 = 0; i2 < input.size(); ++i2) {
            final ItemStack item = input.getItem(i2);
            if (!item.isEmpty()) {
                if (FireworkRocketRecipe.GUNPOWDER_INGREDIENT.test(item)) {
                    ++i;
                }
                else if (FireworkRocketRecipe.STAR_INGREDIENT.test(item)) {
                    final FireworkExplosion fireworkExplosion = item.get((DataComponentType<? extends FireworkExplosion>)DataComponents.FIREWORK_EXPLOSION);
                    if (fireworkExplosion != null) {
                        list.add(fireworkExplosion);
                    }
                }
            }
        }
        final ItemStack itemStack = new ItemStack(Items.FIREWORK_ROCKET, 3);
        itemStack.set(DataComponents.FIREWORKS, new Fireworks(i, list));
        return itemStack;
    }
    
    @Override
    public RecipeSerializer<FireworkRocketRecipe> getSerializer() {
        return RecipeSerializer.FIREWORK_ROCKET;
    }
    
    static {
        PAPER_INGREDIENT = Ingredient.of(Items.PAPER);
        GUNPOWDER_INGREDIENT = Ingredient.of(Items.GUNPOWDER);
        STAR_INGREDIENT = Ingredient.of(Items.FIREWORK_STAR);
    }
}
