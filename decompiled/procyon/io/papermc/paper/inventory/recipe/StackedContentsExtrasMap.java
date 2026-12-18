// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.inventory.recipe;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.item.crafting.CraftingInput;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import net.minecraft.world.item.ItemStackLinkedSet;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.item.ItemStack;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.entity.player.StackedContents;

public final class StackedContentsExtrasMap
{
    private final StackedContents<ItemOrExact> contents;
    public Object2IntMap<ItemOrExact.Item> regularRemoved;
    public final ObjectSet<ItemStack> exactIngredients;
    
    public StackedContentsExtrasMap(final StackedContents<ItemOrExact> contents) {
        this.regularRemoved = new Object2IntOpenHashMap<ItemOrExact.Item>();
        this.exactIngredients = new ObjectOpenCustomHashSet<ItemStack>(ItemStackLinkedSet.TYPE_AND_TAG);
        this.contents = contents;
    }
    
    public void initialize(final Recipe<?> recipe) {
        this.exactIngredients.clear();
        for (final Ingredient ingredient : recipe.placementInfo().ingredients()) {
            if (ingredient.isExact()) {
                this.exactIngredients.addAll((Collection<?>)ingredient.itemStacks());
            }
        }
    }
    
    public void accountInput(final CraftingInput input) {
        for (final ItemStack item : input.items()) {
            if (!item.isEmpty() && this.accountStack(item, 1)) {
                final ItemOrExact.Item asItem = new ItemOrExact.Item(item);
                if (!this.contents.amounts.containsKey(asItem)) {
                    continue;
                }
                final int amount = this.contents.amounts.removeInt(asItem);
                this.regularRemoved.put(asItem, amount);
            }
        }
    }
    
    public void resetExtras() {
        for (final ItemStack extra : this.exactIngredients) {
            this.contents.amounts.removeInt(new ItemOrExact.Exact(extra));
        }
        for (final Object2IntMap.Entry<ItemOrExact.Item> entry : this.regularRemoved.object2IntEntrySet()) {
            this.contents.amounts.addTo(entry.getKey(), entry.getIntValue());
        }
        this.exactIngredients.clear();
        this.regularRemoved.clear();
    }
    
    public boolean accountStack(final ItemStack stack, final int count) {
        if (this.exactIngredients.contains(stack)) {
            this.contents.account(new ItemOrExact.Exact(stack), count);
            return true;
        }
        return false;
    }
}
