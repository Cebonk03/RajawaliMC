// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.inventory.CrafterInventory;
import org.bukkit.entity.HumanEntity;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventoryCrafter;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.view.CraftCrafterView;
import net.minecraft.world.entity.player.Player;

public class CrafterMenu extends AbstractContainerMenu implements ContainerListener
{
    protected static final int SLOT_COUNT = 9;
    private static final int INV_SLOT_START = 9;
    private static final int INV_SLOT_END = 36;
    private static final int USE_ROW_SLOT_START = 36;
    private static final int USE_ROW_SLOT_END = 45;
    private final ResultContainer resultContainer;
    private final ContainerData containerData;
    private final Player player;
    private final CraftingContainer container;
    @Nullable
    private CraftCrafterView view;
    
    @Override
    public CraftCrafterView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryCrafter inventory = new CraftInventoryCrafter(this.container, this.resultContainer);
        return this.view = new CraftCrafterView(this.player.getBukkitEntity(), inventory, this);
    }
    
    public CrafterMenu(final int containerId, final Inventory playerInventory) {
        super(MenuType.CRAFTER_3x3, containerId);
        this.resultContainer = new ResultContainer();
        this.view = null;
        this.player = playerInventory.player;
        this.containerData = new SimpleContainerData(10);
        this.container = new TransientCraftingContainer(this, 3, 3);
        this.addSlots(playerInventory);
    }
    
    public CrafterMenu(final int containerId, final Inventory playerInventory, final CraftingContainer container, final ContainerData containerData) {
        super(MenuType.CRAFTER_3x3, containerId);
        this.resultContainer = new ResultContainer();
        this.view = null;
        this.player = playerInventory.player;
        this.containerData = containerData;
        AbstractContainerMenu.checkContainerSize(this.container = container, 9);
        container.startOpen(playerInventory.player);
        this.addSlots(playerInventory);
        this.addSlotListener(this);
    }
    
    private void addSlots(final Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int i2 = 0; i2 < 3; ++i2) {
                final int i3 = i2 + i * 3;
                this.addSlot(new CrafterSlot(this.container, i3, 26 + i2 * 18, 17 + i * 18, this));
            }
        }
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.addSlot(new NonInteractiveResultSlot(this.resultContainer, 0, 134, 35));
        this.addDataSlots(this.containerData);
        this.refreshRecipeResult();
    }
    
    public void setSlotState(final int slot, final boolean enabled) {
        final CrafterSlot crafterSlot = (CrafterSlot)this.getSlot(slot);
        this.containerData.set(crafterSlot.index, enabled ? 0 : 1);
        this.broadcastChanges();
    }
    
    public boolean isSlotDisabled(final int slot) {
        return slot > -1 && slot < 9 && this.containerData.get(slot) == 1;
    }
    
    public boolean isPowered() {
        return this.containerData.get(9) == 1;
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex < 9) {
                if (!this.moveItemStackTo(item, 9, 45, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.set(ItemStack.EMPTY);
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
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || this.container.stillValid(player);
    }
    
    private void refreshRecipeResult() {
        final Player player = this.player;
        if (player instanceof final ServerPlayer serverPlayer) {
            final ServerLevel serverLevel = serverPlayer.level();
            final CraftingInput craftInput = this.container.asCraftInput();
            final ItemStack itemStack = CrafterBlock.getPotentialResults(serverLevel, craftInput).map(recipeHolder -> recipeHolder.value().assemble(craftInput, serverLevel.registryAccess())).orElse(ItemStack.EMPTY);
            this.resultContainer.setItem(0, itemStack);
        }
    }
    
    public Container getContainer() {
        return this.container;
    }
    
    @Override
    public void slotChanged(final AbstractContainerMenu containerToSend, final int dataSlotIndex, final ItemStack stack) {
        this.refreshRecipeResult();
    }
    
    @Override
    public void dataChanged(final AbstractContainerMenu containerMenu, final int dataSlotIndex, final int value) {
    }
}
