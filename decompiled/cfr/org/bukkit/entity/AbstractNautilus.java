/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Tameable;
import org.bukkit.entity.Vehicle;
import org.bukkit.inventory.ArmoredSaddledMountInventory;
import org.bukkit.inventory.InventoryHolder;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface AbstractNautilus
extends Tameable,
InventoryHolder,
Vehicle {
    @Override
    public ArmoredSaddledMountInventory getInventory();
}

