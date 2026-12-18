// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.bukkit.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Breeze;

public class CraftBreeze extends CraftMonster implements Breeze
{
    public CraftBreeze(final CraftServer server, final net.minecraft.world.entity.monster.breeze.Breeze entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.breeze.Breeze getHandle() {
        return (net.minecraft.world.entity.monster.breeze.Breeze)super.entity;
    }
    
    @Override
    public void setTarget(final LivingEntity target) {
        super.setTarget(target);
        net.minecraft.world.entity.LivingEntity handle;
        if (target instanceof final CraftLivingEntity craftLivingEntity) {
            handle = craftLivingEntity.getHandle();
        }
        else {
            handle = null;
        }
        final net.minecraft.world.entity.LivingEntity entityLivingTarget = handle;
        this.getHandle().getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, entityLivingTarget);
    }
}
