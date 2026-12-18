// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Spider;

public class CraftSpider extends CraftMonster implements Spider
{
    public CraftSpider(final CraftServer server, final net.minecraft.world.entity.monster.spider.Spider entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.spider.Spider getHandle() {
        return (net.minecraft.world.entity.monster.spider.Spider)super.entity;
    }
}
