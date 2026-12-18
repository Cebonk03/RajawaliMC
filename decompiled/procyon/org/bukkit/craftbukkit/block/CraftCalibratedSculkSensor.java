// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.CalibratedSculkSensor;
import net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity;

public class CraftCalibratedSculkSensor extends CraftSculkSensor<CalibratedSculkSensorBlockEntity> implements CalibratedSculkSensor
{
    public CraftCalibratedSculkSensor(final World world, final CalibratedSculkSensorBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftCalibratedSculkSensor(final CraftCalibratedSculkSensor state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftCalibratedSculkSensor copy() {
        return new CraftCalibratedSculkSensor(this, null);
    }
    
    @Override
    public CraftCalibratedSculkSensor copy(final Location location) {
        return new CraftCalibratedSculkSensor(this, location);
    }
}
