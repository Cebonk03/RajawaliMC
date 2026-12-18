// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.Optionull;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import java.util.UUID;
import net.minecraft.world.entity.Mob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Phantom;

public class CraftPhantom extends CraftMob implements Phantom, CraftEnemy
{
    public CraftPhantom(final CraftServer server, final net.minecraft.world.entity.monster.Phantom entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Phantom getHandle() {
        return (net.minecraft.world.entity.monster.Phantom)super.entity;
    }
    
    @Override
    public int getSize() {
        return this.getHandle().getPhantomSize();
    }
    
    @Override
    public void setSize(final int size) {
        this.getHandle().setPhantomSize(size);
    }
    
    @Override
    public UUID getSpawningEntity() {
        return this.getHandle().spawningEntity;
    }
    
    @Override
    public boolean shouldBurnInDay() {
        return this.getHandle().shouldBurnInDay;
    }
    
    @Override
    public void setShouldBurnInDay(final boolean shouldBurnInDay) {
        this.getHandle().shouldBurnInDay = shouldBurnInDay;
    }
    
    @Override
    public Location getAnchorLocation() {
        return Optionull.map(this.getHandle().anchorPoint, pos -> CraftLocation.toBukkit(pos, this.getHandle().level()));
    }
    
    @Override
    public void setAnchorLocation(final Location location) {
        this.getHandle().anchorPoint = ((location == null) ? null : CraftLocation.toBlockPosition(location));
    }
}
