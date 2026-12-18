// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.Item;
import java.util.Map;

public class FireworkStarRecipe extends CustomRecipe
{
    private static final Map<Item, FireworkExplosion.Shape> SHAPE_BY_ITEM;
    private static final Ingredient TRAIL_INGREDIENT;
    private static final Ingredient TWINKLE_INGREDIENT;
    private static final Ingredient GUNPOWDER_INGREDIENT;
    
    public FireworkStarRecipe(final CraftingBookCategory category) {
        super(category);
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean flag = false;
        boolean flag2 = false;
        boolean flag3 = false;
        boolean flag4 = false;
        boolean flag5 = false;
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                if (FireworkStarRecipe.SHAPE_BY_ITEM.containsKey(item.getItem())) {
                    if (flag3) {
                        return false;
                    }
                    flag3 = true;
                }
                else if (FireworkStarRecipe.TWINKLE_INGREDIENT.test(item)) {
                    if (flag5) {
                        return false;
                    }
                    flag5 = true;
                }
                else if (FireworkStarRecipe.TRAIL_INGREDIENT.test(item)) {
                    if (flag4) {
                        return false;
                    }
                    flag4 = true;
                }
                else if (FireworkStarRecipe.GUNPOWDER_INGREDIENT.test(item)) {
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
        return flag && flag2;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        FireworkExplosion.Shape shape = FireworkExplosion.Shape.SMALL_BALL;
        boolean flag = false;
        boolean flag2 = false;
        final IntList list = new IntArrayList();
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                final FireworkExplosion.Shape shape2 = FireworkStarRecipe.SHAPE_BY_ITEM.get(item.getItem());
                if (shape2 != null) {
                    shape = shape2;
                }
                else if (FireworkStarRecipe.TWINKLE_INGREDIENT.test(item)) {
                    flag = true;
                }
                else if (FireworkStarRecipe.TRAIL_INGREDIENT.test(item)) {
                    flag2 = true;
                }
                else {
                    final Item item2 = item.getItem();
                    if (item2 instanceof final DyeItem dyeItem) {
                        list.add(dyeItem.getDyeColor().getFireworkColor());
                    }
                }
            }
        }
        final ItemStack itemStack = new ItemStack(Items.FIREWORK_STAR);
        itemStack.set(DataComponents.FIREWORK_EXPLOSION, new FireworkExplosion(shape, list, IntList.of(), flag2, flag));
        return itemStack;
    }
    
    @Override
    public RecipeSerializer<FireworkStarRecipe> getSerializer() {
        return RecipeSerializer.FIREWORK_STAR;
    }
    
    static {
        SHAPE_BY_ITEM = Map.of(Items.FIRE_CHARGE, FireworkExplosion.Shape.LARGE_BALL, Items.FEATHER, FireworkExplosion.Shape.BURST, Items.GOLD_NUGGET, FireworkExplosion.Shape.STAR, Items.SKELETON_SKULL, FireworkExplosion.Shape.CREEPER, Items.WITHER_SKELETON_SKULL, FireworkExplosion.Shape.CREEPER, Items.CREEPER_HEAD, FireworkExplosion.Shape.CREEPER, Items.PLAYER_HEAD, FireworkExplosion.Shape.CREEPER, Items.DRAGON_HEAD, FireworkExplosion.Shape.CREEPER, Items.ZOMBIE_HEAD, FireworkExplosion.Shape.CREEPER, Items.PIGLIN_HEAD, FireworkExplosion.Shape.CREEPER);
        TRAIL_INGREDIENT = Ingredient.of(Items.DIAMOND);
        TWINKLE_INGREDIENT = Ingredient.of(Items.GLOWSTONE_DUST);
        GUNPOWDER_INGREDIENT = Ingredient.of(Items.GUNPOWDER);
    }
}
