/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventorySaddledMount;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.LlamaInventory;

public class CraftInventoryLlama
extends CraftInventorySaddledMount
implements LlamaInventory {
    private static transient /* synthetic */ String PZqtJjkbeL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftInventoryLlama(Container inventory, Container bodyArmorInventory, Container saddleInventory) {
        super(inventory, bodyArmorInventory, saddleInventory);
    }

    @Override
    public ItemStack getDecor() {
        return this.getArmor();
    }

    @Override
    public void setDecor(ItemStack stack) {
        this.setArmor(stack);
    }
}

