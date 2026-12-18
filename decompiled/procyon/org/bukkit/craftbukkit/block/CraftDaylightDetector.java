// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.DaylightDetector;
import net.minecraft.world.level.block.entity.DaylightDetectorBlockEntity;

public class CraftDaylightDetector extends CraftBlockEntityState<DaylightDetectorBlockEntity> implements DaylightDetector
{
    public CraftDaylightDetector(final World world, final DaylightDetectorBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftDaylightDetector(final CraftDaylightDetector state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftDaylightDetector copy() {
        return new CraftDaylightDetector(this, null);
    }
    
    @Override
    public CraftDaylightDetector copy(final Location location) {
        return new CraftDaylightDetector(this, location);
    }
}
