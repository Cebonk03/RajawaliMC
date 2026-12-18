// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.Llama;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.TraderLlama;

public class CraftTraderLlama extends CraftLlama implements TraderLlama
{
    public CraftTraderLlama(final CraftServer server, final net.minecraft.world.entity.animal.equine.TraderLlama entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.equine.TraderLlama getHandle() {
        return (net.minecraft.world.entity.animal.equine.TraderLlama)super.entity;
    }
}
