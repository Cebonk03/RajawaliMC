/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.SculkSensor;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;

public class CraftSculkSensor<T extends SculkSensorBlockEntity>
extends CraftBlockEntityState<T>
implements SculkSensor {
    private static transient /* synthetic */ String fmMLBNKNxl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSculkSensor(World world, T blockEntity) {
        super(world, blockEntity);
    }

    protected CraftSculkSensor(CraftSculkSensor<T> state, Location location) {
        super(state, location);
    }

    @Override
    public int getLastVibrationFrequency() {
        return ((SculkSensorBlockEntity)this.getSnapshot()).getLastVibrationFrequency();
    }

    @Override
    public void setLastVibrationFrequency(int lastVibrationFrequency) {
        Preconditions.checkArgument(0 <= lastVibrationFrequency && lastVibrationFrequency <= 15, "Vibration frequency must be between 0-15");
        ((SculkSensorBlockEntity)this.getSnapshot()).lastVibrationFrequency = lastVibrationFrequency;
    }

    @Override
    public CraftSculkSensor<T> copy() {
        return new CraftSculkSensor<T>(this, null);
    }

    @Override
    public CraftSculkSensor<T> copy(Location location) {
        return new CraftSculkSensor<T>(this, location);
    }

    @Override
    public int getListenerRange() {
        return ((SculkSensorBlockEntity)this.getSnapshot()).getListener().getListenerRadius();
    }

    @Override
    public void setListenerRange(int range) {
        Preconditions.checkArgument(range > 0, "Vibration listener range must be greater than 0");
        ((SculkSensorBlockEntity)this.getSnapshot()).rangeOverride = range;
    }
}

