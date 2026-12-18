// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Material;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;
import net.minecraft.world.entity.PathfinderMob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Allay;

public class CraftAllay extends CraftCreature implements Allay
{
    public CraftAllay(final CraftServer server, final net.minecraft.world.entity.animal.allay.Allay entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.allay.Allay getHandle() {
        return (net.minecraft.world.entity.animal.allay.Allay)super.entity;
    }
    
    @Override
    public Inventory getInventory() {
        return new CraftInventory(this.getHandle().getInventory());
    }
    
    @Override
    public boolean canDuplicate() {
        return this.getHandle().canDuplicate();
    }
    
    @Override
    public void setCanDuplicate(final boolean canDuplicate) {
        this.getHandle().setCanDuplicate(canDuplicate);
    }
    
    @Override
    public long getDuplicationCooldown() {
        return this.getHandle().duplicationCooldown;
    }
    
    @Override
    public void setDuplicationCooldown(final long l) {
        this.getHandle().duplicationCooldown = l;
    }
    
    @Override
    public void resetDuplicationCooldown() {
        this.getHandle().resetDuplicationCooldown();
    }
    
    @Override
    public boolean isDancing() {
        return this.getHandle().isDancing();
    }
    
    @Override
    public void startDancing(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(location.getBlock().getType().equals(Material.JUKEBOX), (Object)"The Block in the Location need to be a JukeBox");
        this.getHandle().setJukeboxPlaying(CraftLocation.toBlockPosition(location), true);
    }
    
    @Override
    public void startDancing() {
        this.getHandle().forceDancing = true;
        this.getHandle().setDancing(true);
    }
    
    @Override
    public void stopDancing() {
        this.getHandle().forceDancing = false;
        this.getHandle().jukeboxPos = null;
        this.getHandle().setDancing(false);
    }
    
    @Override
    public Allay duplicateAllay() {
        final net.minecraft.world.entity.animal.allay.Allay nmsAllay = this.getHandle().duplicateAllay();
        return (nmsAllay != null) ? ((Allay)nmsAllay.getBukkitEntity()) : null;
    }
    
    @Override
    public Location getJukebox() {
        final BlockPos nmsJukeboxPos = this.getHandle().jukeboxPos;
        return (nmsJukeboxPos != null) ? CraftLocation.toBukkit(nmsJukeboxPos, this.getWorld()) : null;
    }
}
