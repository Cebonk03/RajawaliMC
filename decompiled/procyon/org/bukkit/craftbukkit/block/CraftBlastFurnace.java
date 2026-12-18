// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlastFurnace;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;

public class CraftBlastFurnace extends CraftFurnace<BlastFurnaceBlockEntity> implements BlastFurnace
{
    public CraftBlastFurnace(final World world, final BlastFurnaceBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftBlastFurnace(final CraftBlastFurnace state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftBlastFurnace copy() {
        return new CraftBlastFurnace(this, null);
    }
    
    @Override
    public CraftBlastFurnace copy(final Location location) {
        return new CraftBlastFurnace(this, location);
    }
}
