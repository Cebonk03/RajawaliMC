// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.SpectralArrow;

public class CraftSpectralArrow extends CraftAbstractArrow implements SpectralArrow
{
    public CraftSpectralArrow(final CraftServer server, final net.minecraft.world.entity.projectile.arrow.SpectralArrow entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.arrow.SpectralArrow getHandle() {
        return (net.minecraft.world.entity.projectile.arrow.SpectralArrow)super.entity;
    }
    
    @Override
    public int getGlowingTicks() {
        return this.getHandle().duration;
    }
    
    @Override
    public void setGlowingTicks(final int duration) {
        this.getHandle().duration = duration;
    }
}
