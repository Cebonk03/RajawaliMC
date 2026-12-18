/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.bukkit.block.Lectern;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.LecternInventory;

public class CraftInventoryLectern
extends CraftInventory
implements LecternInventory {
    public MenuProvider provider;
    private static transient /* synthetic */ String icktJpnEKn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftInventoryLectern(Container inventory) {
        super(inventory);
        if (inventory instanceof LecternBlockEntity.LecternInventory) {
            this.provider = ((LecternBlockEntity.LecternInventory)inventory).getLectern();
        }
    }

    @Override
    public Lectern getHolder() {
        return (Lectern)this.inventory.getOwner();
    }
}

