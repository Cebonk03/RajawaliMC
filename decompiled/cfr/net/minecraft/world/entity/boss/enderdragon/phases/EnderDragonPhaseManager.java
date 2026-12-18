/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.logging.LogUtils;
import java.util.Objects;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import org.bukkit.craftbukkit.entity.CraftEnderDragon;
import org.bukkit.event.entity.EnderDragonChangePhaseEvent;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class EnderDragonPhaseManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final EnderDragon dragon;
    private final @Nullable DragonPhaseInstance[] phases = new DragonPhaseInstance[EnderDragonPhase.getCount()];
    private @Nullable DragonPhaseInstance currentPhase;
    private static transient /* synthetic */ String tHNcofHbOT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EnderDragonPhaseManager(EnderDragon dragon) {
        this.dragon = dragon;
        this.setPhase(EnderDragonPhase.HOVERING);
    }

    public void setPhase(EnderDragonPhase<?> phase) {
        if (this.currentPhase == null || phase != this.currentPhase.getPhase()) {
            EnderDragonChangePhaseEvent event;
            if (this.currentPhase != null) {
                this.currentPhase.end();
            }
            if (!(event = new EnderDragonChangePhaseEvent((CraftEnderDragon)this.dragon.getBukkitEntity(), this.currentPhase == null ? null : CraftEnderDragon.getBukkitPhase(this.currentPhase.getPhase()), CraftEnderDragon.getBukkitPhase(phase))).callEvent()) {
                return;
            }
            phase = CraftEnderDragon.getMinecraftPhase(event.getNewPhase());
            this.currentPhase = this.getPhase(phase);
            if (!this.dragon.level().isClientSide()) {
                this.dragon.getEntityData().set(EnderDragon.DATA_PHASE, phase.getId());
            }
            LOGGER.debug("Dragon is now in phase {} on the {}", (Object)phase, (Object)(this.dragon.level().isClientSide() ? "client" : "server"));
            this.currentPhase.begin();
        }
    }

    public DragonPhaseInstance getCurrentPhase() {
        return Objects.requireNonNull(this.currentPhase);
    }

    public <T extends DragonPhaseInstance> T getPhase(EnderDragonPhase<T> phase) {
        int id = phase.getId();
        DragonPhaseInstance dragonPhaseInstance = this.phases[id];
        if (dragonPhaseInstance == null) {
            this.phases[id] = dragonPhaseInstance = phase.createInstance(this.dragon);
        }
        return (T)dragonPhaseInstance;
    }
}

