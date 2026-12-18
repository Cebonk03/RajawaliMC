/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import com.google.common.base.Preconditions;
import net.minecraft.world.inventory.LecternMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.LecternInventory;
import org.bukkit.inventory.view.LecternView;

public class CraftLecternView
extends CraftInventoryView<LecternMenu, LecternInventory>
implements LecternView {
    private static transient /* synthetic */ String ClZrBgQAMi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftLecternView(HumanEntity player, LecternInventory viewing, LecternMenu container) {
        super(player, viewing, container);
    }

    @Override
    public int getPage() {
        return ((LecternMenu)this.container).getPage();
    }

    @Override
    public void setPage(int page) {
        Preconditions.checkArgument(page >= 0, "The minimum page is 0");
        ((LecternMenu)this.container).setData(0, page);
    }
}

