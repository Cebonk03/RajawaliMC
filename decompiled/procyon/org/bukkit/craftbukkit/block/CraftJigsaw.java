// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Jigsaw;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

public class CraftJigsaw extends CraftBlockEntityState<JigsawBlockEntity> implements Jigsaw
{
    public CraftJigsaw(final World world, final JigsawBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftJigsaw(final CraftJigsaw state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftJigsaw copy() {
        return new CraftJigsaw(this, null);
    }
    
    @Override
    public CraftJigsaw copy(final Location location) {
        return new CraftJigsaw(this, location);
    }
}
