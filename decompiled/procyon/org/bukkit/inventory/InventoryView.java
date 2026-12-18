// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

public interface InventoryView
{
    public static final int OUTSIDE = -999;
    
    @NotNull
    Inventory getTopInventory();
    
    @NotNull
    Inventory getBottomInventory();
    
    @NotNull
    HumanEntity getPlayer();
    
    @NotNull
    InventoryType getType();
    
    void setItem(final int p0, @Nullable final ItemStack p1);
    
    @Nullable
    ItemStack getItem(final int p0);
    
    void setCursor(@Nullable final ItemStack p0);
    
    @NotNull
    ItemStack getCursor();
    
    @Nullable
    Inventory getInventory(final int p0);
    
    int convertSlot(final int p0);
    
    @NotNull
    InventoryType.SlotType getSlotType(final int p0);
    
    void open();
    
    void close();
    
    int countSlots();
    
    boolean setProperty(@NotNull final Property p0, final int p1);
    
    @NotNull
    default Component title() {
        return LegacyComponentSerializer.legacySection().deserialize(this.getTitle());
    }
    
    @Deprecated
    @NotNull
    String getTitle();
    
    @Deprecated(since = "1.21.1")
    @NotNull
    String getOriginalTitle();
    
    @Deprecated(since = "1.21.1")
    void setTitle(@NotNull final String p0);
    
    @ApiStatus.Experimental
    @Nullable
    MenuType getMenuType();
    
    @Deprecated(forRemoval = true, since = "1.21")
    public enum Property
    {
        BREW_TIME(0, InventoryType.BREWING), 
        FUEL_TIME(1, InventoryType.BREWING), 
        BURN_TIME(0, InventoryType.FURNACE), 
        TICKS_FOR_CURRENT_FUEL(1, InventoryType.FURNACE), 
        COOK_TIME(2, InventoryType.FURNACE), 
        TICKS_FOR_CURRENT_SMELTING(3, InventoryType.FURNACE), 
        ENCHANT_BUTTON1(0, InventoryType.ENCHANTING), 
        ENCHANT_BUTTON2(1, InventoryType.ENCHANTING), 
        ENCHANT_BUTTON3(2, InventoryType.ENCHANTING), 
        ENCHANT_XP_SEED(3, InventoryType.ENCHANTING), 
        ENCHANT_ID1(4, InventoryType.ENCHANTING), 
        ENCHANT_ID2(5, InventoryType.ENCHANTING), 
        ENCHANT_ID3(6, InventoryType.ENCHANTING), 
        ENCHANT_LEVEL1(7, InventoryType.ENCHANTING), 
        ENCHANT_LEVEL2(8, InventoryType.ENCHANTING), 
        ENCHANT_LEVEL3(9, InventoryType.ENCHANTING), 
        LEVELS(0, InventoryType.BEACON), 
        PRIMARY_EFFECT(1, InventoryType.BEACON), 
        SECONDARY_EFFECT(2, InventoryType.BEACON), 
        REPAIR_COST(0, InventoryType.ANVIL), 
        BOOK_PAGE(0, InventoryType.LECTERN);
        
        int id;
        InventoryType style;
        
        private Property(final int id, final InventoryType appliesTo) {
            this.id = id;
            this.style = appliesTo;
        }
        
        @NotNull
        public InventoryType getType() {
            return this.style;
        }
        
        @ApiStatus.Internal
        public int getId() {
            return this.id;
        }
    }
}
