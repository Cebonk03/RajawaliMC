// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.LeashHitch;

public class CraftLeash extends CraftBlockAttachedEntity implements LeashHitch
{
    public CraftLeash(final CraftServer server, final LeashFenceKnotEntity entity) {
        super(server, entity);
    }
    
    @Override
    public LeashFenceKnotEntity getHandle() {
        return (LeashFenceKnotEntity)super.entity;
    }
    
    @Override
    public boolean setFacingDirection(final BlockFace face, final boolean force) {
        Preconditions.checkArgument(face == BlockFace.SELF, "%s is not a valid facing direction", face);
        return force || this.getHandle().generation || this.getHandle().survives();
    }
    
    @Override
    public BlockFace getFacing() {
        return BlockFace.SELF;
    }
    
    @Override
    public BlockFace getAttachedFace() {
        return BlockFace.SELF;
    }
    
    public void setFacingDirection(final BlockFace face) {
    }
}
