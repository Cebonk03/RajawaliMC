/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import com.google.common.base.Preconditions;
import net.minecraft.world.inventory.CrafterMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.CrafterInventory;
import org.bukkit.inventory.view.CrafterView;

public class CraftCrafterView
extends CraftInventoryView<CrafterMenu, CrafterInventory>
implements CrafterView {
    private static transient /* synthetic */ String FYgGxMwoHA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftCrafterView(HumanEntity player, CrafterInventory viewing, CrafterMenu container) {
        super(player, viewing, container);
    }

    @Override
    public boolean isSlotDisabled(int slot) {
        return ((CrafterMenu)this.container).isSlotDisabled(slot);
    }

    @Override
    public boolean isPowered() {
        return ((CrafterMenu)this.container).isPowered();
    }

    @Override
    public void setSlotDisabled(int slot, boolean disabled) {
        Preconditions.checkArgument(slot >= 0 && slot < 9, "Invalid slot index %s for Crafter", slot);
        ((CrafterMenu)this.container).setSlotState(slot, !disabled);
    }
}

