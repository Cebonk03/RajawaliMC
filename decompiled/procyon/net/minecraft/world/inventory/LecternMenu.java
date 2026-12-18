// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerTakeLecternBookEvent;
import io.papermc.paper.event.player.PlayerLecternPageChangeEvent;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.inventory.LecternInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryLectern;
import org.bukkit.entity.Player;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.view.CraftLecternView;
import net.minecraft.world.Container;

public class LecternMenu extends AbstractContainerMenu
{
    private static final int DATA_COUNT = 1;
    private static final int SLOT_COUNT = 1;
    public static final int BUTTON_PREV_PAGE = 1;
    public static final int BUTTON_NEXT_PAGE = 2;
    public static final int BUTTON_TAKE_BOOK = 3;
    public static final int BUTTON_PAGE_JUMP_RANGE_START = 100;
    private final Container lectern;
    private final ContainerData lecternData;
    @Nullable
    private CraftLecternView view;
    private final Player player;
    
    @Override
    public CraftLecternView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryLectern inventory = new CraftInventoryLectern(this.lectern);
        return this.view = new CraftLecternView(this.player, inventory, this);
    }
    
    public LecternMenu(final int containerId, final Inventory playerinventory) {
        this(containerId, new SimpleContainer(1), new SimpleContainerData(1), playerinventory);
    }
    
    public LecternMenu(final int containerId, final Container lectern, final ContainerData lecternData, final Inventory playerinventory) {
        super(MenuType.LECTERN, containerId);
        this.view = null;
        AbstractContainerMenu.checkContainerSize(lectern, 1);
        AbstractContainerMenu.checkContainerDataCount(lecternData, 1);
        this.lectern = lectern;
        this.lecternData = lecternData;
        this.addSlot(new Slot(lectern, 0, 0, 0) {
            @Override
            public void setChanged() {
                super.setChanged();
                LecternMenu.this.slotsChanged(super.container);
            }
        });
        this.addDataSlots(lecternData);
        this.player = (Player)playerinventory.player.getBukkitEntity();
    }
    
    @Override
    public boolean clickMenuButton(final net.minecraft.world.entity.player.Player player, final int id) {
        if (id >= 100) {
            final int i = id - 100;
            this.setData(0, i);
            return true;
        }
        switch (id) {
            case 1: {
                final int i = this.lecternData.get(0);
                final CraftInventoryLectern bukkitView = ((CraftInventoryView<T, CraftInventoryLectern>)this.getBukkitView()).getTopInventory();
                final PlayerLecternPageChangeEvent playerLecternPageChangeEvent = new PlayerLecternPageChangeEvent((Player)player.getBukkitEntity(), bukkitView.getHolder(), bukkitView.getBook(), PlayerLecternPageChangeEvent.PageChangeDirection.LEFT, i, i - 1);
                if (!playerLecternPageChangeEvent.callEvent()) {
                    return false;
                }
                this.setData(0, playerLecternPageChangeEvent.getNewPage());
                return true;
            }
            case 2: {
                final int i = this.lecternData.get(0);
                final CraftInventoryLectern bukkitView = ((CraftInventoryView<T, CraftInventoryLectern>)this.getBukkitView()).getTopInventory();
                final PlayerLecternPageChangeEvent playerLecternPageChangeEvent = new PlayerLecternPageChangeEvent((Player)player.getBukkitEntity(), bukkitView.getHolder(), bukkitView.getBook(), PlayerLecternPageChangeEvent.PageChangeDirection.RIGHT, i, i + 1);
                if (!playerLecternPageChangeEvent.callEvent()) {
                    return false;
                }
                this.setData(0, playerLecternPageChangeEvent.getNewPage());
                return true;
            }
            case 3: {
                if (!player.mayBuild()) {
                    return false;
                }
                final PlayerTakeLecternBookEvent event = new PlayerTakeLecternBookEvent(this.player, ((CraftInventoryView<T, LecternInventory>)this.getBukkitView()).getTopInventory().getHolder());
                Bukkit.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return false;
                }
                final ItemStack itemStack = this.lectern.removeItemNoUpdate(0);
                this.lectern.setChanged();
                if (!player.getInventory().add(itemStack)) {
                    player.drop(itemStack, false);
                }
                return true;
            }
            default: {
                return false;
            }
        }
    }
    
    @Override
    public ItemStack quickMoveStack(final net.minecraft.world.entity.player.Player player, final int slotIndex) {
        return ItemStack.EMPTY;
    }
    
    @Override
    public void setData(final int id, final int data) {
        super.setData(id, data);
        this.broadcastChanges();
    }
    
    @Override
    public boolean stillValid(final net.minecraft.world.entity.player.Player player) {
        return (!(this.lectern instanceof LecternBlockEntity.LecternInventory) || ((LecternBlockEntity.LecternInventory)this.lectern).getLectern().hasBook()) && (!super.checkReachable || this.lectern.stillValid(player));
    }
    
    public ItemStack getBook() {
        return this.lectern.getItem(0);
    }
    
    public int getPage() {
        return this.lecternData.get(0);
    }
}
