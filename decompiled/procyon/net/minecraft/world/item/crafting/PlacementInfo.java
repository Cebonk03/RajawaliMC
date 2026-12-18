// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import java.util.Iterator;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import java.util.Optional;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;

public class PlacementInfo
{
    public static final int EMPTY_SLOT = -1;
    public static final PlacementInfo NOT_PLACEABLE;
    private final List<Ingredient> ingredients;
    private final IntList slotsToIngredientIndex;
    
    private PlacementInfo(final List<Ingredient> ingredients, final IntList slotsToIngredientIndex) {
        this.ingredients = ingredients;
        this.slotsToIngredientIndex = slotsToIngredientIndex;
    }
    
    public static PlacementInfo create(final Ingredient ingredient) {
        return ingredient.isEmpty() ? PlacementInfo.NOT_PLACEABLE : new PlacementInfo(List.of(ingredient), IntList.of(0));
    }
    
    public static PlacementInfo createFromOptionals(final List<Optional<Ingredient>> optionals) {
        final int size = optionals.size();
        final List<Ingredient> list = new ArrayList<Ingredient>(size);
        final IntList list2 = new IntArrayList(size);
        int i = 0;
        for (final Optional<Ingredient> optional : optionals) {
            if (optional.isPresent()) {
                final Ingredient ingredient = optional.get();
                if (ingredient.isEmpty()) {
                    return PlacementInfo.NOT_PLACEABLE;
                }
                list.add(ingredient);
                list2.add(i++);
            }
            else {
                list2.add(-1);
            }
        }
        return new PlacementInfo(list, list2);
    }
    
    public static PlacementInfo create(final List<Ingredient> ingredients) {
        final int size = ingredients.size();
        final IntList list = new IntArrayList(size);
        for (int i = 0; i < size; ++i) {
            final Ingredient ingredient = ingredients.get(i);
            if (ingredient.isEmpty()) {
                return PlacementInfo.NOT_PLACEABLE;
            }
            list.add(i);
        }
        return new PlacementInfo(ingredients, list);
    }
    
    public IntList slotsToIngredientIndex() {
        return this.slotsToIngredientIndex;
    }
    
    public List<Ingredient> ingredients() {
        return this.ingredients;
    }
    
    public boolean isImpossibleToPlace() {
        return this.slotsToIngredientIndex.isEmpty();
    }
    
    static {
        NOT_PLACEABLE = new PlacementInfo(List.of(), IntList.of());
    }
}
