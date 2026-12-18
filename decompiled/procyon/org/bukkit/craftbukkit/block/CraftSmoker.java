// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Smoker;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;

public class CraftSmoker extends CraftFurnace<SmokerBlockEntity> implements Smoker
{
    public CraftSmoker(final World world, final SmokerBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftSmoker(final CraftSmoker state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftSmoker copy() {
        return new CraftSmoker(this, null);
    }
    
    @Override
    public CraftSmoker copy(final Location location) {
        return new CraftSmoker(this, location);
    }
}
