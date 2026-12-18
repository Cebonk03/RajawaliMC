// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.TestInstanceBlock;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;

public class CraftTestInstanceBlock extends CraftBlockEntityState<TestInstanceBlockEntity> implements TestInstanceBlock
{
    public CraftTestInstanceBlock(final World world, final TestInstanceBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftTestInstanceBlock(final CraftTestInstanceBlock state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftTestInstanceBlock copy() {
        return new CraftTestInstanceBlock(this, null);
    }
    
    @Override
    public CraftTestInstanceBlock copy(final Location location) {
        return new CraftTestInstanceBlock(this, location);
    }
}
