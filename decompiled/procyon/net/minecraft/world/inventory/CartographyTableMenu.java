// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.inventory.InventoryView;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.item.MapItem;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryHolder;
import java.util.function.Supplier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryCartography;
import net.minecraft.world.Container;
import org.bukkit.entity.Player;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CartographyTableMenu extends AbstractContainerMenu
{
    @Nullable
    private CraftInventoryView view;
    private final Player player;
    public static final int MAP_SLOT = 0;
    public static final int ADDITIONAL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int USE_ROW_SLOT_START = 30;
    private static final int USE_ROW_SLOT_END = 39;
    private final ContainerLevelAccess access;
    long lastSoundTime;
    public final Container container;
    private final ResultContainer resultContainer;
    
    @Override
    public CraftInventoryView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryCartography inventory = new CraftInventoryCartography(this.container, this.resultContainer);
        return this.view = new CraftInventoryView(this.player, (I)inventory, (T)this);
    }
    
    public CartographyTableMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }
    
    public CartographyTableMenu(final int containerId, final Inventory playerInventory, final ContainerLevelAccess access) {
        super(MenuType.CARTOGRAPHY_TABLE, containerId);
        this.view = null;
        this.container = new SimpleContainer(this.createBlockHolder(access), 2) {
            @Override
            public void setChanged() {
                CartographyTableMenu.this.slotsChanged(this);
                super.setChanged();
            }
            
            @Override
            public Location getLocation() {
                return access.getLocation();
            }
        };
        this.resultContainer = new ResultContainer(this, this.createBlockHolder(access)) {
            @Override
            public void setChanged() {
                super.setChanged();
            }
            
            @Override
            public Location getLocation() {
                return access.getLocation();
            }
        };
        this.access = access;
        this.addSlot(new Slot(this, this.container, 0, 15, 15) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return stack.has(DataComponents.MAP_ID);
            }
        });
        this.addSlot(new Slot(this, this.container, 1, 15, 52) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return stack.is(Items.PAPER) || stack.is(Items.MAP) || stack.is(Items.GLASS_PANE);
            }
        });
        this.addSlot(new Slot(this.resultContainer, 2, 145, 39) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return false;
            }
            
            @Override
            public void onTake(final net.minecraft.world.entity.player.Player player, final ItemStack stack) {
                CartographyTableMenu.this.slots.get(0).remove(1);
                CartographyTableMenu.this.slots.get(1).remove(1);
                stack.getItem().onCraftedBy(stack, player);
                access.execute((level, blockPos) -> {
                    final long gameTime = level.getGameTime();
                    if (CartographyTableMenu.this.lastSoundTime != gameTime) {
                        level.playSound(null, blockPos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1.0f, 1.0f);
                        CartographyTableMenu.this.lastSoundTime = gameTime;
                    }
                    return;
                });
                super.onTake(player, stack);
            }
        });
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.player = (Player)playerInventory.player.getBukkitEntity();
    }
    
    @Override
    public boolean stillValid(final net.minecraft.world.entity.player.Player player) {
        return !super.checkReachable || AbstractContainerMenu.stillValid(this.access, player, Blocks.CARTOGRAPHY_TABLE);
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        final ItemStack item = this.container.getItem(0);
        final ItemStack item2 = this.container.getItem(1);
        final ItemStack item3 = this.resultContainer.getItem(2);
        if (item3.isEmpty() || (!item.isEmpty() && !item2.isEmpty())) {
            if (!item.isEmpty() && !item2.isEmpty()) {
                this.setupResultSlot(item, item2, item3);
            }
        }
        else {
            this.resultContainer.removeItemNoUpdate(2);
        }
        CraftEventFactory.callPrepareResultEvent(this, 2);
    }
    
    private void setupResultSlot(final ItemStack map, final ItemStack firstSlotStack, final ItemStack resultOutput) {
        this.access.execute((level, pos) -> {
            final MapItemSavedData savedData = MapItem.getSavedData(map, level);
            if (savedData != null) {
                ItemStack itemStack;
                if (firstSlotStack.is(Items.PAPER) && !savedData.locked && savedData.scale < 4) {
                    itemStack = map.copyWithCount(1);
                    itemStack.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.SCALE);
                    this.broadcastChanges();
                }
                else if (firstSlotStack.is(Items.GLASS_PANE) && !savedData.locked) {
                    itemStack = map.copyWithCount(1);
                    itemStack.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.LOCK);
                    this.broadcastChanges();
                }
                else if (!firstSlotStack.is(Items.MAP)) {
                    this.resultContainer.removeItemNoUpdate(2);
                    this.broadcastChanges();
                    return;
                }
                else {
                    itemStack = map.copyWithCount(2);
                    this.broadcastChanges();
                }
                if (!ItemStack.matches(itemStack, resultOutput)) {
                    this.resultContainer.setItem(2, itemStack);
                    this.broadcastChanges();
                }
            }
        });
    }
    
    @Override
    public boolean canTakeItemForPickAll(final ItemStack stack, final Slot slot) {
        return slot.container != this.resultContainer && super.canTakeItemForPickAll(stack, slot);
    }
    
    @Override
    public ItemStack quickMoveStack(final net.minecraft.world.entity.player.Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex == 2) {
                item.getItem().onCraftedBy(item, player);
                if (!this.moveItemStackTo(item, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            else if (slotIndex != 1 && slotIndex != 0) {
                if (item.has(DataComponents.MAP_ID)) {
                    if (!this.moveItemStackTo(item, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (!item.is(Items.PAPER) && !item.is(Items.MAP) && !item.is(Items.GLASS_PANE)) {
                    if (slotIndex >= 3 && slotIndex < 30) {
                        if (!this.moveItemStackTo(item, 30, 39, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                    else if (slotIndex >= 30 && slotIndex < 39 && !this.moveItemStackTo(item, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (!this.moveItemStackTo(item, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 3, 39, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            slot.setChanged();
            if (item.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, item);
            this.broadcastChanges();
        }
        return itemStack;
    }
    
    @Override
    public void removed(final net.minecraft.world.entity.player.Player player) {
        super.removed(player);
        this.resultContainer.removeItemNoUpdate(2);
        this.access.execute((level, pos) -> this.clearContainer(player, this.container));
    }
}
