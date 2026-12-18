// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Ambient;

public class CraftAmbient extends CraftMob implements Ambient
{
    public CraftAmbient(final CraftServer server, final AmbientCreature entity) {
        super(server, entity);
    }
    
    @Override
    public AmbientCreature getHandle() {
        return (AmbientCreature)super.entity;
    }
}
