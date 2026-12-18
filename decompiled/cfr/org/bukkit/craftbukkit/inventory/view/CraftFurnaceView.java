/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import net.minecraft.world.inventory.AbstractFurnaceMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.view.FurnaceView;

public class CraftFurnaceView
extends CraftInventoryView<AbstractFurnaceMenu, FurnaceInventory>
implements FurnaceView {
    private static transient /* synthetic */ String NdorUDWdjC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftFurnaceView(HumanEntity player, FurnaceInventory viewing, AbstractFurnaceMenu container) {
        super(player, viewing, container);
    }

    @Override
    public float getCookTime() {
        return ((AbstractFurnaceMenu)this.container).getBurnProgress();
    }

    @Override
    public float getBurnTime() {
        return ((AbstractFurnaceMenu)this.container).getLitProgress();
    }

    @Override
    public boolean isBurning() {
        return ((AbstractFurnaceMenu)this.container).isLit();
    }

    @Override
    public void setCookTime(int cookProgress, int cookDuration) {
        ((AbstractFurnaceMenu)this.container).setData(2, cookProgress);
        ((AbstractFurnaceMenu)this.container).setData(3, cookDuration);
    }

    @Override
    public void setBurnTime(int burnProgress, int burnDuration) {
        ((AbstractFurnaceMenu)this.container).setData(0, burnProgress);
        ((AbstractFurnaceMenu)this.container).setData(1, burnDuration);
    }
}

