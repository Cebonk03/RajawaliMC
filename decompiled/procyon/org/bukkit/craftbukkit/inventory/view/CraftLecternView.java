// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view;

import com.google.common.base.Preconditions;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.view.LecternView;
import org.bukkit.inventory.LecternInventory;
import net.minecraft.world.inventory.LecternMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CraftLecternView extends CraftInventoryView<LecternMenu, LecternInventory> implements LecternView
{
    public CraftLecternView(final HumanEntity player, final LecternInventory viewing, final LecternMenu container) {
        super(player, viewing, container);
    }
    
    @Override
    public int getPage() {
        return ((LecternMenu)super.container).getPage();
    }
    
    @Override
    public void setPage(final int page) {
        Preconditions.checkArgument(page >= 0, (Object)"The minimum page is 0");
        ((LecternMenu)super.container).setData(0, page);
    }
}
