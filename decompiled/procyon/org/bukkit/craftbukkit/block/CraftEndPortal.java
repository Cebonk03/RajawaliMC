// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;

public class CraftEndPortal extends CraftBlockEntityState<TheEndPortalBlockEntity>
{
    public CraftEndPortal(final World world, final TheEndPortalBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftEndPortal(final CraftEndPortal state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftEndPortal copy() {
        return new CraftEndPortal(this, null);
    }
    
    @Override
    public CraftEndPortal copy(final Location location) {
        return new CraftEndPortal(this, location);
    }
}
