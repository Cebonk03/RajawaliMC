// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.util;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import java.util.HashMap;
import org.bukkit.event.inventory.InventoryType;
import java.util.Map;

public final class CraftInventoryCreator
{
    public static final CraftInventoryCreator INSTANCE;
    private final CraftCustomInventoryConverter defaultConverter;
    private final Map<InventoryType, InventoryConverter> converterMap;
    
    private CraftInventoryCreator() {
        this.defaultConverter = new CraftCustomInventoryConverter();
        (this.converterMap = new HashMap<InventoryType, InventoryConverter>()).put(InventoryType.CHEST, this.defaultConverter);
        this.converterMap.put(InventoryType.DISPENSER, new CraftBlockInventoryConverter.Dispenser());
        this.converterMap.put(InventoryType.DROPPER, new CraftBlockInventoryConverter.Dropper());
        this.converterMap.put(InventoryType.FURNACE, new CraftBlockInventoryConverter.Furnace());
        this.converterMap.put(InventoryType.WORKBENCH, this.defaultConverter);
        this.converterMap.put(InventoryType.ENCHANTING, this.defaultConverter);
        this.converterMap.put(InventoryType.BREWING, new CraftBlockInventoryConverter.BrewingStand());
        this.converterMap.put(InventoryType.PLAYER, this.defaultConverter);
        this.converterMap.put(InventoryType.MERCHANT, this.defaultConverter);
        this.converterMap.put(InventoryType.ENDER_CHEST, this.defaultConverter);
        this.converterMap.put(InventoryType.ANVIL, this.defaultConverter);
        this.converterMap.put(InventoryType.SMITHING, this.defaultConverter);
        this.converterMap.put(InventoryType.BEACON, this.defaultConverter);
        this.converterMap.put(InventoryType.HOPPER, new CraftBlockInventoryConverter.Hopper());
        this.converterMap.put(InventoryType.SHULKER_BOX, this.defaultConverter);
        this.converterMap.put(InventoryType.BARREL, this.defaultConverter);
        this.converterMap.put(InventoryType.BLAST_FURNACE, new CraftBlockInventoryConverter.BlastFurnace());
        this.converterMap.put(InventoryType.LECTERN, new CraftBlockInventoryConverter.Lectern());
        this.converterMap.put(InventoryType.SMOKER, new CraftBlockInventoryConverter.Smoker());
        this.converterMap.put(InventoryType.LOOM, this.defaultConverter);
        this.converterMap.put(InventoryType.CARTOGRAPHY, this.defaultConverter);
        this.converterMap.put(InventoryType.GRINDSTONE, this.defaultConverter);
        this.converterMap.put(InventoryType.STONECUTTER, this.defaultConverter);
        this.converterMap.put(InventoryType.SMITHING_NEW, this.defaultConverter);
        this.converterMap.put(InventoryType.CRAFTER, new CraftBlockInventoryConverter.Crafter());
    }
    
    public Inventory createInventory(final InventoryHolder holder, final InventoryType type) {
        return this.converterMap.get(type).createInventory(holder, type);
    }
    
    public Inventory createInventory(final InventoryHolder holder, final InventoryType type, final Component title) {
        return this.converterMap.get(type).createInventory(holder, type, title);
    }
    
    public Inventory createInventory(final InventoryHolder holder, final InventoryType type, final String title) {
        return this.converterMap.get(type).createInventory(holder, type, title);
    }
    
    public Inventory createInventory(final InventoryHolder holder, final int size) {
        return this.defaultConverter.createInventory(holder, size);
    }
    
    public Inventory createInventory(final InventoryHolder holder, final int size, final Component title) {
        return this.defaultConverter.createInventory(holder, size, title);
    }
    
    public Inventory createInventory(final InventoryHolder holder, final int size, final String title) {
        return this.defaultConverter.createInventory(holder, size, title);
    }
    
    static {
        INSTANCE = new CraftInventoryCreator();
    }
    
    public interface InventoryConverter
    {
        Inventory createInventory(final InventoryHolder p0, final InventoryType p1);
        
        Inventory createInventory(final InventoryHolder p0, final InventoryType p1, final Component p2);
        
        Inventory createInventory(final InventoryHolder p0, final InventoryType p1, final String p2);
    }
}
