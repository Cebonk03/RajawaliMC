// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.recipebook;

import com.google.common.collect.Lists;
import java.util.Objects;
import java.util.ArrayList;
import net.minecraft.world.item.ItemStack;
import java.util.Iterator;
import io.papermc.paper.inventory.recipe.ItemOrExact;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.inventory.Slot;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.crafting.Recipe;

public class ServerPlaceRecipe<R extends Recipe<?>>
{
    private static final int ITEM_NOT_FOUND = -1;
    private final Inventory inventory;
    private final CraftingMenuAccess<R> menu;
    private final boolean useMaxItems;
    private final int gridWidth;
    private final int gridHeight;
    private final List<Slot> inputGridSlots;
    private final List<Slot> slotsToClear;
    
    public static <I extends RecipeInput, R extends Recipe<I>> RecipeBookMenu.PostPlaceAction placeRecipe(final CraftingMenuAccess<R> menu, final int gridWidth, final int gridHeight, final List<Slot> inputGridSlots, final List<Slot> slotsToClear, final Inventory inventory, final RecipeHolder<R> recipe, final boolean useMaxItems, final boolean isCreative) {
        final ServerPlaceRecipe<R> serverPlaceRecipe = new ServerPlaceRecipe<R>(menu, inventory, useMaxItems, gridWidth, gridHeight, inputGridSlots, slotsToClear);
        if (!isCreative && !serverPlaceRecipe.testClearGrid()) {
            return RecipeBookMenu.PostPlaceAction.NOTHING;
        }
        final StackedItemContents stackedItemContents = new StackedItemContents();
        stackedItemContents.initializeExtras(recipe.value(), null);
        inventory.fillStackedContents(stackedItemContents);
        menu.fillCraftSlotsStackedContents(stackedItemContents);
        return serverPlaceRecipe.tryPlaceRecipe(recipe, stackedItemContents);
    }
    
    private ServerPlaceRecipe(final CraftingMenuAccess<R> menu, final Inventory inventory, final boolean useMaxItems, final int gridWidth, final int gridHeight, final List<Slot> inputGridSlots, final List<Slot> slotsToClear) {
        this.menu = menu;
        this.inventory = inventory;
        this.useMaxItems = useMaxItems;
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.inputGridSlots = inputGridSlots;
        this.slotsToClear = slotsToClear;
    }
    
    private RecipeBookMenu.PostPlaceAction tryPlaceRecipe(final RecipeHolder<R> recipe, final StackedItemContents stackedItemContents) {
        if (stackedItemContents.canCraft(recipe.value(), null)) {
            this.placeRecipe(recipe, stackedItemContents);
            this.inventory.setChanged();
            return RecipeBookMenu.PostPlaceAction.NOTHING;
        }
        this.clearGrid();
        this.inventory.setChanged();
        return RecipeBookMenu.PostPlaceAction.PLACE_GHOST_RECIPE;
    }
    
    private void clearGrid() {
        for (final Slot slot : this.slotsToClear) {
            final ItemStack itemStack = slot.getItem().copy();
            this.inventory.placeItemBackInInventory(itemStack, false);
            slot.set(itemStack);
        }
        this.menu.clearCraftingContent();
    }
    
    private void placeRecipe(final RecipeHolder<R> recipe, final StackedItemContents stackedItemContents) {
        final boolean flag = this.menu.recipeMatches(recipe);
        final int biggestCraftableStack = stackedItemContents.getBiggestCraftableStack(recipe.value(), null);
        if (flag) {
            for (final Slot slot : this.inputGridSlots) {
                final ItemStack item = slot.getItem();
                if (!item.isEmpty() && Math.min(biggestCraftableStack, item.getMaxStackSize()) < item.getCount() + 1) {
                    return;
                }
            }
        }
        final int i = this.calculateAmountToCraft(biggestCraftableStack, flag);
        final List<ItemOrExact> list = new ArrayList<ItemOrExact>();
        final Recipe<?> value = recipe.value();
        final int maxCount = i;
        final List<ItemOrExact> obj = list;
        Objects.requireNonNull(obj);
        if (stackedItemContents.canCraft(value, maxCount, (StackedContents.Output<ItemOrExact>)obj::add)) {
            final int i2 = clampToMaxStackSize(i, list);
            if (i2 != i) {
                list.clear();
                final Recipe<?> value2 = recipe.value();
                final int maxCount2 = i2;
                final List<ItemOrExact> obj2 = list;
                Objects.requireNonNull(obj2);
                if (!stackedItemContents.canCraft(value2, maxCount2, (StackedContents.Output<ItemOrExact>)obj2::add)) {
                    return;
                }
            }
            this.clearGrid();
            PlaceRecipeHelper.placeRecipe(this.gridWidth, this.gridHeight, recipe.value(), (Iterable<Object>)recipe.value().placementInfo().slotsToIngredientIndex(), (item1, slot1, x, y) -> {
                if (item1 != -1) {
                    final Slot slot2 = this.inputGridSlots.get(slot1);
                    final ItemOrExact holder = list.get(item1);
                    int i3 = i1;
                    while (i3 > 0) {
                        i3 = this.moveItemToGrid(slot2, holder, i3);
                        if (i3 == -1) {
                            return;
                        }
                    }
                }
            });
        }
    }
    
    private static int clampToMaxStackSize(int amount, final List<ItemOrExact> items) {
        for (final ItemOrExact holder : items) {
            amount = Math.min(amount, holder.getMaxStackSize());
        }
        return amount;
    }
    
    private int calculateAmountToCraft(final int max, final boolean recipeMatches) {
        if (this.useMaxItems) {
            return max;
        }
        if (recipeMatches) {
            int i = Integer.MAX_VALUE;
            for (final Slot slot : this.inputGridSlots) {
                final ItemStack item = slot.getItem();
                if (!item.isEmpty() && i > item.getCount()) {
                    i = item.getCount();
                }
            }
            if (i != Integer.MAX_VALUE) {
                ++i;
            }
            return i;
        }
        return 1;
    }
    
    private int moveItemToGrid(final Slot slot, final ItemOrExact item, final int count) {
        final ItemStack item2 = slot.getItem();
        final int i = this.inventory.findSlotMatchingCraftingIngredient(item, item2);
        if (i == -1) {
            return -1;
        }
        final ItemStack item3 = this.inventory.getItem(i);
        ItemStack itemStack;
        if (count < item3.getCount()) {
            itemStack = this.inventory.removeItem(i, count);
        }
        else {
            itemStack = this.inventory.removeItemNoUpdate(i);
        }
        final int count2 = itemStack.getCount();
        if (item2.isEmpty()) {
            slot.set(itemStack);
        }
        else {
            item2.grow(count2);
        }
        return count - count2;
    }
    
    private boolean testClearGrid() {
        final List<ItemStack> list = (List<ItemStack>)Lists.newArrayList();
        final int amountOfFreeSlotsInInventory = this.getAmountOfFreeSlotsInInventory();
        for (final Slot slot : this.inputGridSlots) {
            final ItemStack itemStack = slot.getItem().copy();
            if (!itemStack.isEmpty()) {
                final int slotWithRemainingSpace = this.inventory.getSlotWithRemainingSpace(itemStack);
                if (slotWithRemainingSpace == -1 && list.size() <= amountOfFreeSlotsInInventory) {
                    for (final ItemStack itemStack2 : list) {
                        if (ItemStack.isSameItem(itemStack2, itemStack) && itemStack2.getCount() != itemStack2.getMaxStackSize() && itemStack2.getCount() + itemStack.getCount() <= itemStack2.getMaxStackSize()) {
                            itemStack2.grow(itemStack.getCount());
                            itemStack.setCount(0);
                            break;
                        }
                    }
                    if (itemStack.isEmpty()) {
                        continue;
                    }
                    if (list.size() >= amountOfFreeSlotsInInventory) {
                        return false;
                    }
                    list.add(itemStack);
                }
                else {
                    if (slotWithRemainingSpace == -1) {
                        return false;
                    }
                    continue;
                }
            }
        }
        return true;
    }
    
    private int getAmountOfFreeSlotsInInventory() {
        int i = 0;
        for (final ItemStack itemStack : this.inventory.getNonEquipmentItems()) {
            if (itemStack.isEmpty()) {
                ++i;
            }
        }
        return i;
    }
    
    public interface CraftingMenuAccess<T extends Recipe<?>>
    {
        void fillCraftSlotsStackedContents(final StackedItemContents p0);
        
        void clearCraftingContent();
        
        boolean recipeMatches(final RecipeHolder<T> p0);
    }
}
