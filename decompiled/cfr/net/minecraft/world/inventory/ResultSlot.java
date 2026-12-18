/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.inventory;

import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import io.papermc.paper.event.inventory.ItemCraftedEvent;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;

public class ResultSlot
extends Slot {
    private final CraftingContainer craftSlots;
    private final net.minecraft.world.entity.player.Player player;
    private int removeCount;
    private static transient /* synthetic */ String LHFfumptUs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ResultSlot(net.minecraft.world.entity.player.Player player, CraftingContainer craftSlots, Container container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.player = player;
        this.craftSlots = craftSlots;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack remove(int amount) {
        if (this.hasItem()) {
            this.removeCount += Math.min(amount, this.getItem().getCount());
        }
        return super.remove(amount);
    }

    @Override
    protected void onQuickCraft(ItemStack stack, int amount) {
        this.removeCount += amount;
        this.checkTakeAchievements(stack);
        if (!stack.isEmpty()) {
            new ItemCraftedEvent((Player)((Object)this.player.getBukkitEntity()), CraftItemStack.asBukkitCopy(stack)).callEvent();
        }
    }

    @Override
    protected void onSwapCraft(int numItemsCrafted) {
        this.removeCount += numItemsCrafted;
    }

    @Override
    protected void checkTakeAchievements(ItemStack stack) {
        Container container;
        if (this.removeCount > 0) {
            stack.onCraftedBy(this.player, this.removeCount);
        }
        if ((container = this.container) instanceof RecipeCraftingHolder) {
            RecipeCraftingHolder recipeCraftingHolder = (RecipeCraftingHolder)((Object)container);
            recipeCraftingHolder.awardUsedRecipes(this.player, this.craftSlots.getItems());
        }
        this.removeCount = 0;
    }

    private static NonNullList<ItemStack> copyAllInputItems(CraftingInput input) {
        InternalBackedNonNullList list = new InternalBackedNonNullList(input.size());
        for (int i = 0; i < ((NonNullList)list).size(); ++i) {
            ((NonNullList)list).set(i, input.getItem(i));
        }
        return list;
    }

    private NonNullList<ItemStack> getRemainingItems(CraftingInput input, Level level) {
        NonNullList nonNullList;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            nonNullList = serverLevel.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, (Level)serverLevel, this.craftSlots.getCurrentRecipe()).map(recipe -> ((CraftingRecipe)recipe.value()).getRemainingItems(input)).orElseGet(() -> ResultSlot.copyAllInputItems(input));
        } else {
            nonNullList = CraftingRecipe.defaultCraftingReminder(input);
        }
        return nonNullList;
    }

    @Override
    public void onTake(net.minecraft.world.entity.player.Player player, ItemStack stack) {
        if (!stack.isEmpty()) {
            new ItemCraftedEvent((Player)((Object)player.getBukkitEntity()), CraftItemStack.asBukkitCopy(stack)).callEvent();
        }
        this.checkTakeAchievements(stack);
        CraftingInput.Positioned positionedCraftInput = this.craftSlots.asPositionedCraftInput();
        CraftingInput craftingInput = positionedCraftInput.input();
        int left = positionedCraftInput.left();
        int top = positionedCraftInput.top();
        NonNullList<ItemStack> remainingItems = this.getRemainingItems(craftingInput, player.level());
        for (int i = 0; i < craftingInput.height(); ++i) {
            for (int i1 = 0; i1 < craftingInput.width(); ++i1) {
                int i2 = i1 + left + (i + top) * this.craftSlots.getWidth();
                ItemStack item = this.craftSlots.getItem(i2);
                ItemStack itemStack = remainingItems.get(i1 + i * craftingInput.width());
                if (!item.isEmpty()) {
                    this.craftSlots.removeItem(i2, 1);
                    item = this.craftSlots.getItem(i2);
                }
                if (itemStack.isEmpty()) continue;
                if (item.isEmpty()) {
                    this.craftSlots.setItem(i2, itemStack);
                    continue;
                }
                if (ItemStack.isSameItemSameComponents(item, itemStack)) {
                    itemStack.grow(item.getCount());
                    this.craftSlots.setItem(i2, itemStack);
                    continue;
                }
                if (this.player.getInventory().add(itemStack)) continue;
                this.player.drop(itemStack, false);
            }
        }
    }

    @Override
    public boolean isFake() {
        return true;
    }
}

