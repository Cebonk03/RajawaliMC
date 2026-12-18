/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.entity.CraftMonster;
import org.bukkit.entity.Breeze;

public class CraftBreeze
extends CraftMonster
implements Breeze {
    private static transient /* synthetic */ String ZCQHIAXFTU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBreeze(CraftServer server, net.minecraft.world.entity.monster.breeze.Breeze entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.monster.breeze.Breeze getHandle() {
        return (net.minecraft.world.entity.monster.breeze.Breeze)this.entity;
    }

    @Override
    public void setTarget(org.bukkit.entity.LivingEntity target) {
        LivingEntity livingEntity;
        super.setTarget(target);
        if (target instanceof CraftLivingEntity) {
            CraftLivingEntity craftLivingEntity = (CraftLivingEntity)target;
            livingEntity = craftLivingEntity.getHandle();
        } else {
            livingEntity = null;
        }
        LivingEntity entityLivingTarget = livingEntity;
        this.getHandle().getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, entityLivingTarget);
    }
}

