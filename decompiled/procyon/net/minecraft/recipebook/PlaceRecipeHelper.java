// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.recipebook;

import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.Recipe;

public interface PlaceRecipeHelper
{
    default <T> void placeRecipe(final int width, final int height, final Recipe<?> recipe, final Iterable<T> ingredients, final Output<T> output) {
        if (recipe instanceof final ShapedRecipe shapedRecipe) {
            placeRecipe(width, height, shapedRecipe.getWidth(), shapedRecipe.getHeight(), ingredients, output);
        }
        else {
            placeRecipe(width, height, width, height, ingredients, output);
        }
    }
    
    default <T> void placeRecipe(final int gridWidth, final int gridHeight, final int width, final int height, final Iterable<T> ingredients, final Output<T> output) {
        final Iterator<T> iterator = ingredients.iterator();
        int i = 0;
        for (int i2 = 0; i2 < gridHeight; ++i2) {
            boolean flag = height < gridHeight / 2.0f;
            int floor = Mth.floor(gridHeight / 2.0f - height / 2.0f);
            if (flag && floor > i2) {
                i += gridWidth;
                ++i2;
            }
            for (int i3 = 0; i3 < gridWidth; ++i3) {
                if (!iterator.hasNext()) {
                    return;
                }
                flag = (width < gridWidth / 2.0f);
                floor = Mth.floor(gridWidth / 2.0f - width / 2.0f);
                int i4 = width;
                boolean flag2 = i3 < width;
                if (flag) {
                    i4 = floor + width;
                    flag2 = (floor <= i3 && i3 < floor + width);
                }
                if (flag2) {
                    output.addItemToSlot(iterator.next(), i, i3, i2);
                }
                else if (i4 == i3) {
                    i += gridWidth - i3;
                    break;
                }
                ++i;
            }
        }
    }
    
    @FunctionalInterface
    public interface Output<T>
    {
        void addItemToSlot(final T p0, final int p1, final int p2, final int p3);
    }
}
