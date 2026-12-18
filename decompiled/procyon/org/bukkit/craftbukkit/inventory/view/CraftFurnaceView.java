// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view;

import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.view.FurnaceView;
import org.bukkit.inventory.FurnaceInventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CraftFurnaceView extends CraftInventoryView<AbstractFurnaceMenu, FurnaceInventory> implements FurnaceView
{
    public CraftFurnaceView(final HumanEntity player, final FurnaceInventory viewing, final AbstractFurnaceMenu container) {
        super(player, viewing, container);
    }
    
    @Override
    public float getCookTime() {
        return ((AbstractFurnaceMenu)super.container).getBurnProgress();
    }
    
    @Override
    public float getBurnTime() {
        return ((AbstractFurnaceMenu)super.container).getLitProgress();
    }
    
    @Override
    public boolean isBurning() {
        return ((AbstractFurnaceMenu)super.container).isLit();
    }
    
    @Override
    public void setCookTime(final int cookProgress, final int cookDuration) {
        ((T)super.container).setData(2, cookProgress);
        ((T)super.container).setData(3, cookDuration);
    }
    
    @Override
    public void setBurnTime(final int burnProgress, final int burnDuration) {
        ((T)super.container).setData(0, burnProgress);
        ((T)super.container).setData(1, burnDuration);
    }
}
