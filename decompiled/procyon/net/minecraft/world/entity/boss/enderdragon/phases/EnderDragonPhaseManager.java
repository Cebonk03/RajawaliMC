// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.logging.LogUtils;
import java.util.Objects;
import org.bukkit.event.entity.EnderDragonChangePhaseEvent;
import org.bukkit.craftbukkit.entity.CraftEnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.slf4j.Logger;

public class EnderDragonPhaseManager
{
    private static final Logger LOGGER;
    private final EnderDragon dragon;
    private final DragonPhaseInstance[] phases;
    private DragonPhaseInstance currentPhase;
    
    public EnderDragonPhaseManager(final EnderDragon dragon) {
        this.phases = new DragonPhaseInstance[EnderDragonPhase.getCount()];
        this.dragon = dragon;
        this.setPhase(EnderDragonPhase.HOVERING);
    }
    
    public void setPhase(EnderDragonPhase<?> phase) {
        if (this.currentPhase == null || phase != this.currentPhase.getPhase()) {
            if (this.currentPhase != null) {
                this.currentPhase.end();
            }
            final EnderDragonChangePhaseEvent event = new EnderDragonChangePhaseEvent((org.bukkit.entity.EnderDragon)this.dragon.getBukkitEntity(), (this.currentPhase == null) ? null : CraftEnderDragon.getBukkitPhase(this.currentPhase.getPhase()), CraftEnderDragon.getBukkitPhase(phase));
            if (!event.callEvent()) {
                return;
            }
            phase = CraftEnderDragon.getMinecraftPhase(event.getNewPhase());
            this.currentPhase = this.getPhase(phase);
            if (!this.dragon.level().isClientSide()) {
                this.dragon.getEntityData().set(EnderDragon.DATA_PHASE, phase.getId());
            }
            EnderDragonPhaseManager.LOGGER.debug("Dragon is now in phase {} on the {}", phase, this.dragon.level().isClientSide() ? "client" : "server");
            this.currentPhase.begin();
        }
    }
    
    public DragonPhaseInstance getCurrentPhase() {
        return Objects.requireNonNull(this.currentPhase);
    }
    
    public <T extends DragonPhaseInstance> T getPhase(final EnderDragonPhase<T> phase) {
        final int id = phase.getId();
        DragonPhaseInstance dragonPhaseInstance = this.phases[id];
        if (dragonPhaseInstance == null) {
            dragonPhaseInstance = phase.createInstance(this.dragon);
            this.phases[id] = dragonPhaseInstance;
        }
        return (T)dragonPhaseInstance;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
