// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.InventoryView;
import java.util.Iterator;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.view.CraftAnvilView;
import java.util.function.Consumer;
import com.google.common.base.Preconditions;
import net.minecraft.world.Container;
import org.bukkit.Location;
import org.bukkit.inventory.AnvilInventory;

public class CraftInventoryAnvil extends CraftResultInventory implements AnvilInventory
{
    private static final int DEFAULT_REPAIR_COST = 0;
    private static final int DEFAULT_REPAIR_COST_AMOUNT = 0;
    private static final int DEFAULT_MAXIMUM_REPAIR_COST = 40;
    private final Location location;
    private String renameText;
    private int repairCost;
    private int repairCostAmount;
    private int maximumRepairCost;
    
    public CraftInventoryAnvil(final Location location, final Container inventory, final Container resultInventory) {
        super(inventory, resultInventory);
        this.location = location;
        this.renameText = null;
        this.repairCost = 0;
        this.repairCostAmount = 0;
        this.maximumRepairCost = 40;
    }
    
    @Override
    public Location getLocation() {
        return this.location;
    }
    
    @Override
    public String getRenameText() {
        this.syncWithArbitraryViewValue(cav -> this.renameText = cav.getRenameText());
        return this.renameText;
    }
    
    @Override
    public int getRepairCostAmount() {
        this.syncWithArbitraryViewValue(cav -> this.repairCostAmount = cav.getRepairItemCountCost());
        return this.repairCostAmount;
    }
    
    @Override
    public void setRepairCostAmount(final int amount) {
        this.repairCostAmount = amount;
        this.syncViews(cav -> cav.setRepairItemCountCost(amount));
    }
    
    @Override
    public int getRepairCost() {
        this.syncWithArbitraryViewValue(cav -> this.repairCost = cav.getRepairCost());
        return this.repairCost;
    }
    
    @Override
    public void setRepairCost(final int i) {
        this.repairCost = i;
        this.syncViews(cav -> cav.setRepairCost(i));
    }
    
    @Override
    public int getMaximumRepairCost() {
        this.syncWithArbitraryViewValue(cav -> this.maximumRepairCost = cav.getMaximumRepairCost());
        return this.maximumRepairCost;
    }
    
    @Override
    public void setMaximumRepairCost(final int levels) {
        Preconditions.checkArgument(levels >= 0, (Object)"Maximum repair cost must be positive (or 0)");
        this.maximumRepairCost = levels;
        this.syncViews(cav -> cav.setMaximumRepairCost(levels));
    }
    
    public boolean isRepairCostSet() {
        return this.repairCost != 0;
    }
    
    public boolean isRepairCostAmountSet() {
        return this.repairCostAmount != 0;
    }
    
    public boolean isMaximumRepairCostSet() {
        return this.maximumRepairCost != 40;
    }
    
    private void syncViews(final Consumer<CraftAnvilView> consumer) {
        for (final HumanEntity viewer : this.getViewers()) {
            final InventoryView openInventory = viewer.getOpenInventory();
            if (openInventory instanceof final CraftAnvilView cav) {
                consumer.accept(cav);
            }
        }
    }
    
    private void syncWithArbitraryViewValue(final Consumer<CraftAnvilView> consumer) {
        if (this.getViewers().isEmpty()) {
            return;
        }
        final HumanEntity entity = this.getViewers().get(0);
        if (entity != null) {
            final InventoryView openInventory = entity.getOpenInventory();
            if (openInventory instanceof final CraftAnvilView cav) {
                consumer.accept(cav);
            }
        }
    }
}
