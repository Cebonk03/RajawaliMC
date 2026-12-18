// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.inventory.InventoryView;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.recipebook.ServerPlaceRecipe;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.resources.ResourceKey;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.view.CraftFurnaceView;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.Container;

public abstract class AbstractFurnaceMenu extends RecipeBookMenu
{
    public static final int INGREDIENT_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    public static final int SLOT_COUNT = 3;
    public static final int DATA_COUNT = 4;
    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int USE_ROW_SLOT_START = 30;
    private static final int USE_ROW_SLOT_END = 39;
    final Container container;
    private final ContainerData data;
    protected final Level level;
    private final RecipeType<? extends AbstractCookingRecipe> recipeType;
    private final RecipePropertySet acceptedInputs;
    private final RecipeBookType recipeBookType;
    @Nullable
    private CraftFurnaceView view;
    private final Inventory inventory;
    
    @Override
    public CraftFurnaceView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryFurnace inventory = new CraftInventoryFurnace((AbstractFurnaceBlockEntity)this.container);
        return this.view = new CraftFurnaceView(this.inventory.player.getBukkitEntity(), inventory, this);
    }
    
    protected AbstractFurnaceMenu(final MenuType<?> menuType, final RecipeType<? extends AbstractCookingRecipe> recipeType, final ResourceKey<RecipePropertySet> acceptedInputs, final RecipeBookType recipeBookType, final int containerId, final Inventory inventory) {
        this(menuType, recipeType, acceptedInputs, recipeBookType, containerId, inventory, new SimpleContainer(3), new SimpleContainerData(4));
    }
    
    protected AbstractFurnaceMenu(final MenuType<?> menuType, final RecipeType<? extends AbstractCookingRecipe> recipeType, final ResourceKey<RecipePropertySet> acceptedInputs, final RecipeBookType recipeBookType, final int containerId, final Inventory inventory, final Container container, final ContainerData data) {
        super(menuType, containerId);
        this.view = null;
        this.recipeType = recipeType;
        this.recipeBookType = recipeBookType;
        AbstractContainerMenu.checkContainerSize(container, 3);
        AbstractContainerMenu.checkContainerDataCount(data, 4);
        this.container = container;
        this.data = data;
        this.level = inventory.player.level();
        this.acceptedInputs = this.level.recipeAccess().propertySet(acceptedInputs);
        this.addSlot(new Slot(container, 0, 56, 17));
        this.addSlot(new FurnaceFuelSlot(this, container, 1, 56, 53));
        this.addSlot(new FurnaceResultSlot(inventory.player, container, 2, 116, 35));
        this.addStandardInventorySlots(this.inventory = inventory, 8, 84);
        this.addDataSlots(data);
    }
    
    @Override
    public void fillCraftSlotsStackedContents(final StackedItemContents stackedItemContents) {
        if (this.container instanceof final StackedContentsCompatible stackedContentsCompatible) {
            stackedContentsCompatible.fillStackedContents(stackedItemContents);
        }
    }
    
    public Slot getResultSlot() {
        return super.slots.get(2);
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || this.container.stillValid(player);
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex == 2) {
                if (!this.moveItemStackTo(item, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            else if (slotIndex != 1 && slotIndex != 0) {
                if (this.canSmelt(item)) {
                    if (!this.moveItemStackTo(item, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (this.isFuel(item)) {
                    if (!this.moveItemStackTo(item, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotIndex >= 3 && slotIndex < 30) {
                    if (!this.moveItemStackTo(item, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotIndex >= 30 && slotIndex < 39 && !this.moveItemStackTo(item, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 3, 39, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            else {
                slot.setChanged();
            }
            if (item.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, item);
        }
        return itemStack;
    }
    
    protected boolean canSmelt(final ItemStack stack) {
        return this.acceptedInputs.test(stack);
    }
    
    protected boolean isFuel(final ItemStack stack) {
        return this.level.fuelValues().isFuel(stack);
    }
    
    public float getBurnProgress() {
        final int i = this.data.get(2);
        final int i2 = this.data.get(3);
        return (i2 != 0 && i != 0) ? Mth.clamp(i / (float)i2, 0.0f, 1.0f) : 0.0f;
    }
    
    public float getLitProgress() {
        int i = this.data.get(1);
        if (i == 0) {
            i = 200;
        }
        return Mth.clamp(this.data.get(0) / (float)i, 0.0f, 1.0f);
    }
    
    public boolean isLit() {
        return this.data.get(0) > 0;
    }
    
    @Override
    public RecipeBookType getRecipeBookType() {
        return this.recipeBookType;
    }
    
    @Override
    public PostPlaceAction handlePlacement(final boolean useMaxItems, final boolean isCreative, final RecipeHolder<?> recipe, final ServerLevel level, final Inventory playerInventory) {
        final List<Slot> list = List.of(this.getSlot(0), this.getSlot(2));
        return ServerPlaceRecipe.placeRecipe(new ServerPlaceRecipe.CraftingMenuAccess<AbstractCookingRecipe>() {
            @Override
            public void fillCraftSlotsStackedContents(final StackedItemContents stackedItemContents) {
                AbstractFurnaceMenu.this.fillCraftSlotsStackedContents(stackedItemContents);
            }
            
            @Override
            public void clearCraftingContent() {
                list.forEach(slot -> slot.set(ItemStack.EMPTY));
            }
            
            @Override
            public boolean recipeMatches(final RecipeHolder<AbstractCookingRecipe> recipe1) {
                return recipe1.value().matches(new SingleRecipeInput(AbstractFurnaceMenu.this.container.getItem(0)), (Level)level);
            }
        }, 1, 1, List.of(this.getSlot(0)), list, playerInventory, recipe, useMaxItems, isCreative);
    }
}
