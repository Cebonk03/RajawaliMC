// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Comparator;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;

public class CraftComparator extends CraftBlockEntityState<ComparatorBlockEntity> implements Comparator
{
    public CraftComparator(final World world, final ComparatorBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftComparator(final CraftComparator state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftComparator copy() {
        return new CraftComparator(this, null);
    }
    
    @Override
    public CraftComparator copy(final Location location) {
        return new CraftComparator(this, location);
    }
}
