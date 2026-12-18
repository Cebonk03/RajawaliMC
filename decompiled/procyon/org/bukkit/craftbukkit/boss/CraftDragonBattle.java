// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.boss;

import java.util.Iterator;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.math.Position;
import net.minecraft.world.level.dimension.end.DragonRespawnAnimation;
import com.google.common.base.Preconditions;
import org.bukkit.World;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.bukkit.craftbukkit.entity.CraftEnderCrystal;
import java.util.List;
import org.bukkit.craftbukkit.CraftWorld;
import java.util.Collections;
import java.util.ArrayList;
import org.bukkit.entity.EnderCrystal;
import java.util.Collection;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.boss.BossBar;
import net.minecraft.world.entity.Entity;
import org.bukkit.entity.EnderDragon;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.bukkit.boss.DragonBattle;

public class CraftDragonBattle implements DragonBattle
{
    private final EndDragonFight handle;
    
    public CraftDragonBattle(final EndDragonFight handle) {
        this.handle = handle;
    }
    
    @Override
    public EnderDragon getEnderDragon() {
        final Entity entity = this.handle.level.getEntity(this.handle.dragonUUID);
        return (entity != null) ? ((EnderDragon)entity.getBukkitEntity()) : null;
    }
    
    @Override
    public BossBar getBossBar() {
        return new CraftBossBar(this.handle.dragonEvent);
    }
    
    @Override
    public Location getEndPortalLocation() {
        if (this.handle.portalLocation == null) {
            return null;
        }
        return CraftLocation.toBukkit(this.handle.portalLocation, this.handle.level);
    }
    
    @Override
    public boolean generateEndPortal(final boolean withPortals) {
        if (this.handle.portalLocation != null || this.handle.findExitPortal() != null) {
            return false;
        }
        this.handle.spawnExitPortal(withPortals);
        return true;
    }
    
    @Override
    public boolean hasBeenPreviouslyKilled() {
        return this.handle.hasPreviouslyKilledDragon();
    }
    
    @Override
    public void setPreviouslyKilled(final boolean previouslyKilled) {
        this.handle.previouslyKilled = previouslyKilled;
    }
    
    @Override
    public void initiateRespawn() {
        this.handle.tryRespawn();
    }
    
    @Override
    public boolean initiateRespawn(Collection<EnderCrystal> list) {
        if (this.hasBeenPreviouslyKilled() && this.getRespawnPhase() == RespawnPhase.NONE) {
            if (this.handle.portalLocation == null) {
                final BlockPattern.BlockPatternMatch patternMatch = this.handle.findExitPortal();
                if (patternMatch == null) {
                    this.handle.spawnExitPortal(true);
                }
            }
            list = (Collection<EnderCrystal>)((list != null) ? new ArrayList<Object>(list) : Collections.emptyList());
            list.removeIf(enderCrystal -> {
                if (enderCrystal == null) {
                    return true;
                }
                else {
                    final World world = enderCrystal.getWorld();
                    return !((CraftWorld)world).getHandle().equals(this.handle.level);
                }
            });
            return this.handle.respawnDragon((List<EndCrystal>)list.stream().map(enderCrystal -> ((CraftEnderCrystal)enderCrystal).getHandle()).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
        }
        return false;
    }
    
    @Override
    public RespawnPhase getRespawnPhase() {
        return this.toBukkitRespawnPhase(this.handle.respawnStage);
    }
    
    @Override
    public boolean setRespawnPhase(final RespawnPhase phase) {
        Preconditions.checkArgument(phase != null && phase != RespawnPhase.NONE, "Invalid respawn phase provided: %s", phase);
        if (this.handle.respawnStage == null) {
            return false;
        }
        this.handle.setRespawnStage(this.toNMSRespawnPhase(phase));
        return true;
    }
    
    @Override
    public void resetCrystals() {
        this.handle.resetSpikeCrystals();
    }
    
    @Override
    public int hashCode() {
        return this.handle.hashCode();
    }
    
    @Override
    public boolean equals(final Object obj) {
        return obj instanceof CraftDragonBattle && ((CraftDragonBattle)obj).handle == this.handle;
    }
    
    private RespawnPhase toBukkitRespawnPhase(final DragonRespawnAnimation phase) {
        return (phase != null) ? RespawnPhase.values()[phase.ordinal()] : RespawnPhase.NONE;
    }
    
    private DragonRespawnAnimation toNMSRespawnPhase(final RespawnPhase phase) {
        return (phase != RespawnPhase.NONE) ? DragonRespawnAnimation.values()[phase.ordinal()] : null;
    }
    
    @Override
    public int getGatewayCount() {
        return 20 - this.handle.gateways.size();
    }
    
    @Override
    public boolean spawnNewGateway() {
        return this.handle.spawnNewGatewayIfPossible();
    }
    
    @Override
    public void spawnNewGateway(final Position position) {
        this.handle.spawnNewGateway(MCUtil.toBlockPos(position));
    }
    
    @Override
    public List<EnderCrystal> getRespawnCrystals() {
        if (this.handle.respawnCrystals == null) {
            return Collections.emptyList();
        }
        final List<EnderCrystal> enderCrystals = new ArrayList<EnderCrystal>();
        for (final EndCrystal endCrystal : this.handle.respawnCrystals) {
            if (!endCrystal.isRemoved() && endCrystal.isAlive() && endCrystal.valid) {
                enderCrystals.add((EnderCrystal)endCrystal.getBukkitEntity());
            }
        }
        return Collections.unmodifiableList((List<? extends EnderCrystal>)enderCrystals);
    }
    
    @Override
    public List<EnderCrystal> getHealingCrystals() {
        final List<EnderCrystal> enderCrystals = new ArrayList<EnderCrystal>();
        for (final EndCrystal endCrystal : this.handle.getSpikeCrystals()) {
            if (!endCrystal.isRemoved() && endCrystal.isAlive() && endCrystal.valid) {
                enderCrystals.add((EnderCrystal)endCrystal.getBukkitEntity());
            }
        }
        return Collections.unmodifiableList((List<? extends EnderCrystal>)enderCrystals);
    }
}
