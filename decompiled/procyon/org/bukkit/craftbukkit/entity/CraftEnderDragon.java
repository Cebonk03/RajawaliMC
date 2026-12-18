// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.craftbukkit.boss.CraftDragonBattle;
import org.bukkit.boss.DragonBattle;
import org.bukkit.boss.BossBar;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import com.google.common.collect.ImmutableSet;
import org.bukkit.entity.ComplexEntityPart;
import java.util.Set;
import net.minecraft.world.entity.Mob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EnderDragon;

public class CraftEnderDragon extends CraftMob implements EnderDragon, CraftEnemy
{
    public CraftEnderDragon(final CraftServer server, final net.minecraft.world.entity.boss.enderdragon.EnderDragon entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.boss.enderdragon.EnderDragon getHandle() {
        return (net.minecraft.world.entity.boss.enderdragon.EnderDragon)super.entity;
    }
    
    @Override
    public Set<ComplexEntityPart> getParts() {
        final ImmutableSet.Builder<ComplexEntityPart> builder = ImmutableSet.builder();
        for (final EnderDragonPart part : this.getHandle().getSubEntities()) {
            builder.add((ComplexEntityPart)part.getBukkitEntity());
        }
        return builder.build();
    }
    
    @Override
    public Phase getPhase() {
        return Phase.values()[this.getHandle().getEntityData().get(net.minecraft.world.entity.boss.enderdragon.EnderDragon.DATA_PHASE)];
    }
    
    @Override
    public void setPhase(final Phase phase) {
        this.getHandle().getPhaseManager().setPhase(getMinecraftPhase(phase));
    }
    
    public static Phase getBukkitPhase(final EnderDragonPhase phase) {
        return Phase.values()[phase.getId()];
    }
    
    public static EnderDragonPhase getMinecraftPhase(final Phase phase) {
        return EnderDragonPhase.getById(phase.ordinal());
    }
    
    @Override
    public BossBar getBossBar() {
        final DragonBattle battle = this.getDragonBattle();
        return (battle != null) ? battle.getBossBar() : null;
    }
    
    @Override
    public DragonBattle getDragonBattle() {
        return (this.getHandle().getDragonFight() != null) ? new CraftDragonBattle(this.getHandle().getDragonFight()) : null;
    }
    
    @Override
    public int getDeathAnimationTicks() {
        return this.getHandle().dragonDeathTime;
    }
    
    @Override
    public Location getPodium() {
        return CraftLocation.toBukkit(this.getHandle().getPodium(), this.getWorld());
    }
    
    @Override
    public void setPodium(final Location location) {
        if (location == null) {
            this.getHandle().setPodium(null);
        }
        else {
            Preconditions.checkArgument(location.getWorld() == null || location.getWorld().equals(this.getWorld()), (Object)"You cannot set a podium in a different world to where the dragon is");
            this.getHandle().setPodium(CraftLocation.toBlockPosition(location));
        }
    }
}
