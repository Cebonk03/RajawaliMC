// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.CreakingHeart;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;

public class CraftCreakingHeart extends CraftBlockEntityState<CreakingHeartBlockEntity> implements CreakingHeart
{
    public CraftCreakingHeart(final World world, final CreakingHeartBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftCreakingHeart(final CraftCreakingHeart state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftCreakingHeart copy() {
        return new CraftCreakingHeart(this, null);
    }
    
    @Override
    public CraftCreakingHeart copy(final Location location) {
        return new CraftCreakingHeart(this, location);
    }
}
