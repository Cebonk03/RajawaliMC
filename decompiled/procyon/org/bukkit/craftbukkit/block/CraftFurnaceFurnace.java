// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;

public class CraftFurnaceFurnace extends CraftFurnace<FurnaceBlockEntity>
{
    public CraftFurnaceFurnace(final World world, final FurnaceBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftFurnaceFurnace(final CraftFurnaceFurnace state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftFurnaceFurnace copy() {
        return new CraftFurnaceFurnace(this, null);
    }
    
    @Override
    public CraftFurnaceFurnace copy(final Location location) {
        return new CraftFurnaceFurnace(this, location);
    }
}
