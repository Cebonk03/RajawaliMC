// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EnderCrystal;

public class CraftEnderCrystal extends CraftEntity implements EnderCrystal
{
    public CraftEnderCrystal(final CraftServer server, final EndCrystal entity) {
        super(server, entity);
    }
    
    @Override
    public EndCrystal getHandle() {
        return (EndCrystal)super.entity;
    }
    
    @Override
    public boolean isShowingBottom() {
        return this.getHandle().showsBottom();
    }
    
    @Override
    public void setShowingBottom(final boolean showing) {
        this.getHandle().setShowBottom(showing);
    }
    
    @Override
    public Location getBeamTarget() {
        final BlockPos pos = this.getHandle().getBeamTarget();
        return (pos == null) ? null : CraftLocation.toBukkit(pos, this.getWorld());
    }
    
    @Override
    public void setBeamTarget(final Location location) {
        if (location == null) {
            this.getHandle().setBeamTarget(null);
        }
        else {
            if (location.getWorld() != this.getWorld()) {
                throw new IllegalArgumentException("Cannot set beam target location to different world");
            }
            this.getHandle().setBeamTarget(CraftLocation.toBlockPosition(location));
        }
    }
}
