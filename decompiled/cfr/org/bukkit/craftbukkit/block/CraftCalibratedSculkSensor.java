/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.CalibratedSculkSensor;
import org.bukkit.craftbukkit.block.CraftSculkSensor;

public class CraftCalibratedSculkSensor
extends CraftSculkSensor<CalibratedSculkSensorBlockEntity>
implements CalibratedSculkSensor {
    private static transient /* synthetic */ String uxusqFTWlh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftCalibratedSculkSensor(World world, CalibratedSculkSensorBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftCalibratedSculkSensor(CraftCalibratedSculkSensor state, Location location) {
        super(state, location);
    }

    @Override
    public CraftCalibratedSculkSensor copy() {
        return new CraftCalibratedSculkSensor(this, null);
    }

    @Override
    public CraftCalibratedSculkSensor copy(Location location) {
        return new CraftCalibratedSculkSensor(this, location);
    }
}

