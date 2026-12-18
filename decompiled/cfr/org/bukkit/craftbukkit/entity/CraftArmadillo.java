/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.bukkit.entity.Armadillo;

public class CraftArmadillo
extends CraftAnimals
implements org.bukkit.entity.Armadillo {
    private static transient /* synthetic */ String hWYTOrciZV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftArmadillo(CraftServer server, Armadillo entity) {
        super(server, entity);
    }

    @Override
    public Armadillo getHandle() {
        return (Armadillo)this.entity;
    }

    @Override
    public Armadillo.State getState() {
        return Armadillo.State.valueOf(this.getHandle().getState().name());
    }

    @Override
    public void rollUp() {
        this.getHandle().getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, 80L);
        this.getHandle().rollUp();
    }

    @Override
    public void rollOut() {
        if (this.getHandle().getBrain().getTimeUntilExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY) <= (long)Armadillo.ArmadilloState.UNROLLING.animationDuration()) {
            return;
        }
        this.getHandle().lastHurtByMob = null;
        this.getHandle().getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, Armadillo.ArmadilloState.UNROLLING.animationDuration());
    }
}

