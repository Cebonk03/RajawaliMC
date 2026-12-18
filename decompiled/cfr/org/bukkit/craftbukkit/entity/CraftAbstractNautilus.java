/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.craftbukkit.CraftInventoryArmoredSaddledMount;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftTameableAnimal;
import org.bukkit.entity.AbstractNautilus;
import org.bukkit.inventory.ArmoredSaddledMountInventory;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftAbstractNautilus
extends CraftTameableAnimal
implements AbstractNautilus {
    private static transient /* synthetic */ String dCDILfqNiq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftAbstractNautilus(CraftServer server, net.minecraft.world.entity.animal.nautilus.AbstractNautilus entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.nautilus.AbstractNautilus getHandle() {
        return (net.minecraft.world.entity.animal.nautilus.AbstractNautilus)this.entity;
    }

    @Override
    public ArmoredSaddledMountInventory getInventory() {
        return new CraftInventoryArmoredSaddledMount(this.getHandle().inventory, this.getHandle().createEquipmentSlotContainer(EquipmentSlot.BODY), this.getHandle().createEquipmentSlotContainer(EquipmentSlot.SADDLE));
    }
}

