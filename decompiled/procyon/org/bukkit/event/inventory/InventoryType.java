// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.MenuType;

public enum InventoryType
{
    CHEST(27, "Chest", (MenuType)MenuType.GENERIC_9X3), 
    DISPENSER(9, "Dispenser", (MenuType)MenuType.GENERIC_3X3), 
    DROPPER(9, "Dropper", (MenuType)MenuType.GENERIC_3X3), 
    FURNACE(3, "Furnace", (MenuType)MenuType.FURNACE), 
    WORKBENCH(10, "Crafting", (MenuType)MenuType.CRAFTING), 
    CRAFTING(5, "Crafting", (MenuType)null, false), 
    ENCHANTING(2, "Enchanting", (MenuType)MenuType.ENCHANTMENT), 
    BREWING(5, "Brewing", (MenuType)MenuType.BREWING_STAND), 
    PLAYER(43, "Player", (MenuType)MenuType.GENERIC_9X4), 
    CREATIVE(9, "Creative", (MenuType)null, false), 
    MERCHANT(3, "Villager", (MenuType)MenuType.MERCHANT, false), 
    ENDER_CHEST(27, "Ender Chest", (MenuType)MenuType.GENERIC_9X3), 
    ANVIL(3, "Repairing", (MenuType)MenuType.ANVIL), 
    SMITHING(4, "Upgrade Gear", (MenuType)MenuType.SMITHING), 
    BEACON(1, "container.beacon", (MenuType)MenuType.BEACON), 
    HOPPER(5, "Item Hopper", (MenuType)MenuType.HOPPER), 
    SHULKER_BOX(27, "Shulker Box", (MenuType)MenuType.SHULKER_BOX), 
    BARREL(27, "Barrel", (MenuType)MenuType.GENERIC_9X3), 
    BLAST_FURNACE(3, "Blast Furnace", (MenuType)MenuType.BLAST_FURNACE), 
    LECTERN(1, "Lectern", (MenuType)MenuType.LECTERN), 
    SMOKER(3, "Smoker", (MenuType)MenuType.SMOKER), 
    LOOM(4, "Loom", (MenuType)MenuType.LOOM), 
    CARTOGRAPHY(3, "Cartography Table", (MenuType)MenuType.CARTOGRAPHY_TABLE), 
    GRINDSTONE(3, "Repair & Disenchant", (MenuType)MenuType.GRINDSTONE), 
    STONECUTTER(2, "Stonecutter", (MenuType)MenuType.STONECUTTER), 
    COMPOSTER(1, "Composter", (MenuType)null, false), 
    CHISELED_BOOKSHELF(6, "Chiseled Bookshelf", (MenuType)null, false), 
    SHELF(3, "Shelf", (MenuType)null, false), 
    JUKEBOX(1, "Jukebox", (MenuType)null, false), 
    DECORATED_POT(1, "Decorated Pot", (MenuType)null, false), 
    CRAFTER(9, "Crafter", (MenuType)MenuType.CRAFTER_3X3), 
    @Deprecated(since = "1.20.1", forRemoval = true)
    SMITHING_NEW(4, "Upgrade Gear", (MenuType)MenuType.SMITHING);
    
    private int size;
    private final String title;
    private final MenuType menuType;
    private final boolean isCreatable;
    private final Component defaultTitleComponent;
    
    public void setDefaultSize(final int size) {
        this.size = size;
    }
    
    public Component defaultTitle() {
        return this.defaultTitleComponent;
    }
    
    private InventoryType(@Nullable final int defaultSize, final String defaultTitle, final MenuType type) {
        this(defaultSize, defaultTitle, type, true);
    }
    
    private InventoryType(@Nullable final int defaultSize, final String defaultTitle, final MenuType type, final boolean isCreatable) {
        this.size = defaultSize;
        this.title = defaultTitle;
        this.menuType = type;
        this.isCreatable = isCreatable;
        this.defaultTitleComponent = Component.text(defaultTitle);
    }
    
    public int getDefaultSize() {
        return this.size;
    }
    
    @Deprecated
    @NotNull
    public String getDefaultTitle() {
        return this.title;
    }
    
    @Nullable
    public MenuType getMenuType() {
        return this.menuType;
    }
    
    public boolean isCreatable() {
        return this.isCreatable;
    }
    
    public enum SlotType
    {
        RESULT, 
        CRAFTING, 
        ARMOR, 
        CONTAINER, 
        QUICKBAR, 
        OUTSIDE, 
        FUEL;
    }
}
