// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.TestBlock;
import net.minecraft.world.level.block.entity.TestBlockEntity;

public class CraftTestBlock extends CraftBlockEntityState<TestBlockEntity> implements TestBlock
{
    public CraftTestBlock(final World world, final TestBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftTestBlock(final CraftTestBlock state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftTestBlock copy() {
        return new CraftTestBlock(this, null);
    }
    
    @Override
    public CraftTestBlock copy(final Location location) {
        return new CraftTestBlock(this, location);
    }
}
