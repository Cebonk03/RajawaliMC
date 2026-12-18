// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.camel.Camel;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.CamelHusk;

public class CraftCamelHusk extends CraftCamel implements CamelHusk
{
    public CraftCamelHusk(final CraftServer server, final net.minecraft.world.entity.animal.camel.CamelHusk entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.camel.CamelHusk getHandle() {
        return (net.minecraft.world.entity.animal.camel.CamelHusk)super.entity;
    }
}
