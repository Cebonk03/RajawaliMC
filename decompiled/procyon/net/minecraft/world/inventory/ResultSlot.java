// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.CraftingInput;
import io.papermc.paper.event.inventory.ItemCraftedEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

public class ResultSlot extends Slot
{
    private final CraftingContainer craftSlots;
    private final Player player;
    private int removeCount;
    
    public ResultSlot(final Player player, final CraftingContainer craftSlots, final Container container, final int slot, final int x, final int y) {
        super(container, slot, x, y);
        this.player = player;
        this.craftSlots = craftSlots;
    }
    
    @Override
    public boolean mayPlace(final ItemStack stack) {
        return false;
    }
    
    @Override
    public ItemStack remove(final int amount) {
        if (this.hasItem()) {
            this.removeCount += Math.min(amount, this.getItem().getCount());
        }
        return super.remove(amount);
    }
    
    @Override
    protected void onQuickCraft(final ItemStack stack, final int amount) {
        this.removeCount += amount;
        this.checkTakeAchievements(stack);
        if (!stack.isEmpty()) {
            new ItemCraftedEvent((org.bukkit.entity.Player)this.player.getBukkitEntity(), CraftItemStack.asBukkitCopy(stack)).callEvent();
        }
    }
    
    @Override
    protected void onSwapCraft(final int numItemsCrafted) {
        this.removeCount += numItemsCrafted;
    }
    
    @Override
    protected void checkTakeAchievements(final ItemStack stack) {
        if (this.removeCount > 0) {
            stack.onCraftedBy(this.player, this.removeCount);
        }
        final Container container = super.container;
        if (container instanceof final RecipeCraftingHolder recipeCraftingHolder) {
            recipeCraftingHolder.awardUsedRecipes(this.player, this.craftSlots.getItems());
        }
        this.removeCount = 0;
    }
    
    private static NonNullList<ItemStack> copyAllInputItems(final CraftingInput input) {
        final NonNullList<ItemStack> list = new InternalBackedNonNullList(input.size());
        for (int i = 0; i < list.size(); ++i) {
            list.set(i, input.getItem(i));
        }
        return list;
    }
    
    private NonNullList<ItemStack> getRemainingItems(final CraftingInput input, final Level level) {
        NonNullList<ItemStack> defaultCraftingReminder;
        if (level instanceof final ServerLevel serverLevel) {
            defaultCraftingReminder = serverLevel.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, serverLevel, this.craftSlots.getCurrentRecipe()).map(recipe -> recipe.value().getRemainingItems(input)).orElseGet(() -> copyAllInputItems(input));
        }
        else {
            defaultCraftingReminder = CraftingRecipe.defaultCraftingReminder(input);
        }
        return defaultCraftingReminder;
    }
    
    @Override
    public void onTake(final Player player, final ItemStack stack) {
        if (!stack.isEmpty()) {
            new ItemCraftedEvent((org.bukkit.entity.Player)player.getBukkitEntity(), CraftItemStack.asBukkitCopy(stack)).callEvent();
        }
        this.checkTakeAchievements(stack);
        final CraftingInput.Positioned positionedCraftInput = this.craftSlots.asPositionedCraftInput();
        final CraftingInput craftingInput = positionedCraftInput.input();
        final int left = positionedCraftInput.left();
        final int top = positionedCraftInput.top();
        final NonNullList<ItemStack> remainingItems = this.getRemainingItems(craftingInput, player.level());
        for (int i = 0; i < craftingInput.height(); ++i) {
            for (int i2 = 0; i2 < craftingInput.width(); ++i2) {
                final int i3 = i2 + left + (i + top) * this.craftSlots.getWidth();
                ItemStack item = this.craftSlots.getItem(i3);
                final ItemStack itemStack = remainingItems.get(i2 + i * craftingInput.width());
                if (!item.isEmpty()) {
                    this.craftSlots.removeItem(i3, 1);
                    item = this.craftSlots.getItem(i3);
                }
                if (!itemStack.isEmpty()) {
                    if (item.isEmpty()) {
                        this.craftSlots.setItem(i3, itemStack);
                    }
                    else if (ItemStack.isSameItemSameComponents(item, itemStack)) {
                        itemStack.grow(item.getCount());
                        this.craftSlots.setItem(i3, itemStack);
                    }
                    else if (!this.player.getInventory().add(itemStack)) {
                        this.player.drop(itemStack, false);
                    }
                }
            }
        }
    }
    
    @Override
    public boolean isFake() {
        return true;
    }
}
