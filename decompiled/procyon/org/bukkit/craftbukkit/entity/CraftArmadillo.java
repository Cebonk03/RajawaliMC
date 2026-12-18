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
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Armadillo;

public class CraftArmadillo extends CraftAnimals implements Armadillo
{
    public CraftArmadillo(final CraftServer server, final net.minecraft.world.entity.animal.armadillo.Armadillo entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.armadillo.Armadillo getHandle() {
        return (net.minecraft.world.entity.animal.armadillo.Armadillo)super.entity;
    }
    
    @Override
    public State getState() {
        return State.valueOf(this.getHandle().getState().name());
    }
    
    @Override
    public void rollUp() {
        this.getHandle().getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, 80L);
        this.getHandle().rollUp();
    }
    
    @Override
    public void rollOut() {
        if (this.getHandle().getBrain().getTimeUntilExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY) <= net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.UNROLLING.animationDuration()) {
            return;
        }
        this.getHandle().lastHurtByMob = null;
        this.getHandle().getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.UNROLLING.animationDuration());
    }
}
