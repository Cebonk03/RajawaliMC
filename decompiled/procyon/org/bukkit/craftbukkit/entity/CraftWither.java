// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Entity;
import com.google.common.base.Preconditions;
import org.bukkit.entity.LivingEntity;
import org.bukkit.craftbukkit.boss.CraftBossBar;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.boss.BossBar;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.Wither;

public class CraftWither extends CraftMonster implements Wither, CraftRangedEntity<WitherBoss>
{
    private BossBar bossBar;
    
    public CraftWither(final CraftServer server, final WitherBoss entity) {
        super(server, entity);
        if (entity.bossEvent != null) {
            this.bossBar = new CraftBossBar(entity.bossEvent);
        }
    }
    
    @Override
    public WitherBoss getHandle() {
        return (WitherBoss)super.entity;
    }
    
    @Override
    public BossBar getBossBar() {
        return this.bossBar;
    }
    
    @Override
    public void setTarget(final Head head, final LivingEntity livingEntity) {
        Preconditions.checkArgument(head != null, (Object)"head cannot be null");
        final int entityId = (livingEntity != null) ? livingEntity.getEntityId() : 0;
        this.getHandle().setAlternativeTarget(head.ordinal(), entityId);
    }
    
    @Override
    public LivingEntity getTarget(final Head head) {
        Preconditions.checkArgument(head != null, (Object)"head cannot be null");
        final int entityId = this.getHandle().getAlternativeTarget(head.ordinal());
        if (entityId == 0) {
            return null;
        }
        final net.minecraft.world.entity.Entity target = this.getHandle().level().getEntity(entityId);
        return (target != null) ? ((LivingEntity)target.getBukkitEntity()) : null;
    }
    
    @Override
    public int getInvulnerabilityTicks() {
        return this.getHandle().getInvulnerableTicks();
    }
    
    @Override
    public void setInvulnerabilityTicks(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks must be >=0");
        this.getHandle().setInvulnerableTicks(ticks);
    }
    
    @Override
    public boolean isCharged() {
        return this.getHandle().isPowered();
    }
    
    @Override
    public int getInvulnerableTicks() {
        return this.getHandle().getInvulnerableTicks();
    }
    
    @Override
    public void setInvulnerableTicks(final int ticks) {
        this.getHandle().setInvulnerableTicks(ticks);
    }
    
    @Override
    public boolean canTravelThroughPortals() {
        return this.getHandle().canUsePortal(false);
    }
    
    @Override
    public void setCanTravelThroughPortals(final boolean value) {
        this.getHandle().setCanTravelThroughPortals(value);
    }
    
    @Override
    public void enterInvulnerabilityPhase() {
        this.getHandle().makeInvulnerable();
    }
}
