// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.ambient.AmbientCreature;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Bat;

public class CraftBat extends CraftAmbient implements Bat
{
    public CraftBat(final CraftServer server, final net.minecraft.world.entity.ambient.Bat entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.ambient.Bat getHandle() {
        return (net.minecraft.world.entity.ambient.Bat)super.entity;
    }
    
    @Override
    public boolean isAwake() {
        return !this.getHandle().isResting();
    }
    
    @Override
    public void setAwake(final boolean state) {
        this.getHandle().setResting(!state);
    }
    
    @Override
    public Location getTargetLocation() {
        final BlockPos pos = this.getHandle().targetPosition;
        if (pos == null) {
            return null;
        }
        return CraftLocation.toBukkit(pos, this.getHandle().level());
    }
    
    @Override
    public void setTargetLocation(final Location location) {
        BlockPos pos = null;
        if (location != null) {
            pos = CraftLocation.toBlockPosition(location);
        }
        this.getHandle().targetPosition = pos;
    }
}
