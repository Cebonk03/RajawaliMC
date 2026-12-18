// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.CopperGolemStatue;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;

public class CraftCopperGolemStatue extends CraftBlockEntityState<CopperGolemStatueBlockEntity> implements CopperGolemStatue
{
    public CraftCopperGolemStatue(final World world, final CopperGolemStatueBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftCopperGolemStatue(final CraftCopperGolemStatue state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftBlockEntityState<CopperGolemStatueBlockEntity> copy() {
        return new CraftCopperGolemStatue(this, null);
    }
    
    @Override
    public CraftBlockEntityState<CopperGolemStatueBlockEntity> copy(final Location location) {
        return new CraftCopperGolemStatue(this, location);
    }
}
