// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import io.papermc.paper.inventory.BrewingSimpleContainerData;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.HumanEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class CraftContainer extends AbstractContainerMenu
{
    private final InventoryView view;
    private InventoryType cachedType;
    private AbstractContainerMenu delegate;
    
    public CraftContainer(final InventoryView view, final Player player, final int id) {
        super(getNotchInventoryType(view.getTopInventory()), id);
        this.view = view;
        final Container top = ((CraftInventory)view.getTopInventory()).getInventory();
        final Inventory bottom = (Inventory)((CraftInventory)view.getBottomInventory()).getInventory();
        this.cachedType = view.getType();
        this.setupSlots(top, bottom, player);
    }
    
    public CraftContainer(final org.bukkit.inventory.Inventory inventory, final Player player, final int id) {
        this(new CraftAbstractInventoryView() {
            private final String originalTitle = (inventory instanceof CraftInventoryCustom) ? ((CraftInventoryCustom)inventory).getTitle() : inventory.getType().getDefaultTitle();
            private String title = this.originalTitle;
            
            @Override
            public org.bukkit.inventory.Inventory getTopInventory() {
                return inventory;
            }
            
            @Override
            public org.bukkit.inventory.Inventory getBottomInventory() {
                return this.getPlayer().getInventory();
            }
            
            @Override
            public HumanEntity getPlayer() {
                return player.getBukkitEntity();
            }
            
            @Override
            public InventoryType getType() {
                return inventory.getType();
            }
            
            @Override
            public Component title() {
                Component component;
                if (inventory instanceof final CraftInventoryCustom custom) {
                    component = custom.title();
                }
                else {
                    component = inventory.getType().defaultTitle();
                }
                return component;
            }
            
            @Override
            public String getTitle() {
                return this.title;
            }
            
            @Override
            public String getOriginalTitle() {
                return this.originalTitle;
            }
            
            @Override
            public void setTitle(final String title) {
                CraftInventoryView.sendInventoryTitleChange(this, title);
                this.title = title;
            }
            
            @Override
            public org.bukkit.inventory.MenuType getMenuType() {
                return CraftMenuType.minecraftToBukkit(CraftContainer.getNotchInventoryType(inventory));
            }
        }, player, id);
    }
    
    @Override
    public InventoryView getBukkitView() {
        return this.view;
    }
    
    public static MenuType getNotchInventoryType(final org.bukkit.inventory.Inventory inventory) {
        final InventoryType type = inventory.getType();
        switch (type) {
            case CHEST:
            case ENDER_CHEST:
            case BARREL: {
                switch (inventory.getSize()) {
                    case 9: {
                        return MenuType.GENERIC_9x1;
                    }
                    case 18: {
                        return MenuType.GENERIC_9x2;
                    }
                    case 27: {
                        return MenuType.GENERIC_9x3;
                    }
                    case 36: {
                        return MenuType.GENERIC_9x4;
                    }
                    case 45: {
                        return MenuType.GENERIC_9x5;
                    }
                    case 54: {
                        return MenuType.GENERIC_9x6;
                    }
                    default: {
                        throw new IllegalArgumentException("Unsupported custom inventory size " + inventory.getSize());
                    }
                }
                break;
            }
            default: {
                final org.bukkit.inventory.MenuType menu = type.getMenuType();
                if (menu == null) {
                    return MenuType.GENERIC_9x3;
                }
                return (MenuType)((CraftMenuType)menu).getHandle();
            }
        }
    }
    
    private void setupSlots(final Container top, final Inventory bottom, final Player entityhuman) {
        final int windowId = -1;
        switch (this.cachedType) {
            case CHEST:
            case ENDER_CHEST:
            case BARREL:
            case PLAYER: {
                this.delegate = new ChestMenu(MenuType.GENERIC_9x3, windowId, bottom, top, top.getContainerSize() / 9);
                break;
            }
            case DISPENSER:
            case DROPPER: {
                this.delegate = new DispenserMenu(windowId, bottom, top);
                break;
            }
            case FURNACE: {
                this.delegate = new FurnaceMenu(windowId, bottom, top, new SimpleContainerData(4));
                break;
            }
            case CRAFTING:
            case WORKBENCH: {
                this.setupWorkbench(top, bottom);
                break;
            }
            case ENCHANTING: {
                this.delegate = new EnchantmentMenu(windowId, bottom);
                break;
            }
            case BREWING: {
                this.delegate = new BrewingStandMenu(windowId, bottom, top, new BrewingSimpleContainerData());
                break;
            }
            case HOPPER: {
                this.delegate = new HopperMenu(windowId, bottom, top);
                break;
            }
            case ANVIL: {
                this.setupAnvil(top, bottom);
                break;
            }
            case BEACON: {
                this.delegate = new BeaconMenu(windowId, bottom);
                break;
            }
            case SHULKER_BOX: {
                this.delegate = new ShulkerBoxMenu(windowId, bottom, top);
                break;
            }
            case BLAST_FURNACE: {
                this.delegate = new BlastFurnaceMenu(windowId, bottom, top, new SimpleContainerData(4));
                break;
            }
            case LECTERN: {
                this.delegate = new LecternMenu(windowId, top, new SimpleContainerData(1), bottom);
                break;
            }
            case SMOKER: {
                this.delegate = new SmokerMenu(windowId, bottom, top, new SimpleContainerData(4));
                break;
            }
            case LOOM: {
                this.delegate = new LoomMenu(windowId, bottom);
                break;
            }
            case CARTOGRAPHY: {
                this.delegate = new CartographyTableMenu(windowId, bottom);
                break;
            }
            case GRINDSTONE: {
                this.delegate = new GrindstoneMenu(windowId, bottom);
                break;
            }
            case STONECUTTER: {
                this.setupStoneCutter(top, bottom);
                break;
            }
            case MERCHANT: {
                this.delegate = new MerchantMenu(windowId, bottom);
                break;
            }
            case SMITHING:
            case SMITHING_NEW: {
                this.setupSmithing(top, bottom);
                break;
            }
            case CRAFTER: {
                this.delegate = new CrafterMenu(windowId, bottom);
                break;
            }
        }
        if (this.delegate != null) {
            super.lastSlots = this.delegate.lastSlots;
            super.slots = this.delegate.slots;
            super.remoteSlots = this.delegate.remoteSlots;
            super.dataSlots = this.delegate.dataSlots;
            super.remoteDataSlots = this.delegate.remoteDataSlots;
        }
        switch (this.cachedType) {
            case WORKBENCH: {
                this.delegate = new CraftingMenu(windowId, bottom);
                break;
            }
            case ANVIL: {
                this.delegate = new AnvilMenu(windowId, bottom);
                break;
            }
        }
    }
    
    private void setupWorkbench(final Container top, final Container bottom) {
        this.addSlot(new Slot(top, 0, 124, 35));
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 3; ++col) {
                this.addSlot(new Slot(top, 1 + col + row * 3, 30 + col * 18, 17 + row * 18));
            }
        }
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(bottom, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(bottom, col, 8 + col * 18, 142));
        }
    }
    
    private void setupAnvil(final Container top, final Container bottom) {
        this.addSlot(new Slot(top, 0, 27, 47));
        this.addSlot(new Slot(top, 1, 76, 47));
        this.addSlot(new Slot(top, 2, 134, 47));
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(bottom, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int row = 0; row < 9; ++row) {
            this.addSlot(new Slot(bottom, row, 8 + row * 18, 142));
        }
    }
    
    private void setupSmithing(final Container top, final Container bottom) {
        this.addSlot(new Slot(top, 0, 8, 48));
        this.addSlot(new Slot(top, 1, 26, 48));
        this.addSlot(new Slot(top, 2, 44, 48));
        this.addSlot(new Slot(top, 3, 98, 48));
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(bottom, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int row = 0; row < 9; ++row) {
            this.addSlot(new Slot(bottom, row, 8 + row * 18, 142));
        }
    }
    
    private void setupStoneCutter(final Container top, final Container bottom) {
        this.addSlot(new Slot(top, 0, 20, 33));
        this.addSlot(new Slot(top, 1, 143, 33));
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(bottom, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int row = 0; row < 9; ++row) {
            this.addSlot(new Slot(bottom, row, 8 + row * 18, 142));
        }
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slot) {
        return (this.delegate != null) ? this.delegate.quickMoveStack(player, slot) : ItemStack.EMPTY;
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return true;
    }
    
    @Override
    public MenuType<?> getType() {
        return getNotchInventoryType(this.view.getTopInventory());
    }
}
