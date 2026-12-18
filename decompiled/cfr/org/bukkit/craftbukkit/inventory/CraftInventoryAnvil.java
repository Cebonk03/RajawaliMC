/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import java.util.function.Consumer;
import net.minecraft.world.Container;
import org.bukkit.Location;
import org.bukkit.craftbukkit.inventory.CraftResultInventory;
import org.bukkit.craftbukkit.inventory.view.CraftAnvilView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.InventoryView;

public class CraftInventoryAnvil
extends CraftResultInventory
implements AnvilInventory {
    private static final int DEFAULT_REPAIR_COST = 0;
    private static final int DEFAULT_REPAIR_COST_AMOUNT = 0;
    private static final int DEFAULT_MAXIMUM_REPAIR_COST = 40;
    private final Location location;
    private String renameText;
    private int repairCost;
    private int repairCostAmount;
    private int maximumRepairCost;
    private static transient /* synthetic */ String jtzUMSvnXt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftInventoryAnvil(Location location, Container inventory, Container resultInventory) {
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
        this.syncWithArbitraryViewValue(cav -> {
            this.renameText = cav.getRenameText();
        });
        return this.renameText;
    }

    @Override
    public int getRepairCostAmount() {
        this.syncWithArbitraryViewValue(cav -> {
            this.repairCostAmount = cav.getRepairItemCountCost();
        });
        return this.repairCostAmount;
    }

    @Override
    public void setRepairCostAmount(int amount) {
        this.repairCostAmount = amount;
        this.syncViews(cav -> cav.setRepairItemCountCost(amount));
    }

    @Override
    public int getRepairCost() {
        this.syncWithArbitraryViewValue(cav -> {
            this.repairCost = cav.getRepairCost();
        });
        return this.repairCost;
    }

    @Override
    public void setRepairCost(int i) {
        this.repairCost = i;
        this.syncViews(cav -> cav.setRepairCost(i));
    }

    @Override
    public int getMaximumRepairCost() {
        this.syncWithArbitraryViewValue(cav -> {
            this.maximumRepairCost = cav.getMaximumRepairCost();
        });
        return this.maximumRepairCost;
    }

    @Override
    public void setMaximumRepairCost(int levels) {
        Preconditions.checkArgument(levels >= 0, "Maximum repair cost must be positive (or 0)");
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

    private void syncViews(Consumer<CraftAnvilView> consumer) {
        for (HumanEntity viewer : this.getViewers()) {
            InventoryView inventoryView = viewer.getOpenInventory();
            if (!(inventoryView instanceof CraftAnvilView)) continue;
            CraftAnvilView cav = (CraftAnvilView)inventoryView;
            consumer.accept(cav);
        }
    }

    private void syncWithArbitraryViewValue(Consumer<CraftAnvilView> consumer) {
        InventoryView inventoryView;
        if (this.getViewers().isEmpty()) {
            return;
        }
        HumanEntity entity = this.getViewers().get(0);
        if (entity != null && (inventoryView = entity.getOpenInventory()) instanceof CraftAnvilView) {
            CraftAnvilView cav = (CraftAnvilView)inventoryView;
            consumer.accept(cav);
        }
    }
}

