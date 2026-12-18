// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.LlamaSpit;

public class CraftLlamaSpit extends AbstractProjectile implements LlamaSpit
{
    public CraftLlamaSpit(final CraftServer server, final net.minecraft.world.entity.projectile.LlamaSpit entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.LlamaSpit getHandle() {
        return (net.minecraft.world.entity.projectile.LlamaSpit)super.entity;
    }
}
