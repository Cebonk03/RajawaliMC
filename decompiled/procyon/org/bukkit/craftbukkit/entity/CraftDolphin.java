// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.Optionull;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.AgeableMob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Dolphin;

public class CraftDolphin extends CraftAgeable implements Dolphin
{
    public CraftDolphin(final CraftServer server, final net.minecraft.world.entity.animal.dolphin.Dolphin entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.dolphin.Dolphin getHandle() {
        return (net.minecraft.world.entity.animal.dolphin.Dolphin)super.entity;
    }
    
    @Override
    public int getMoistness() {
        return this.getHandle().getMoistnessLevel();
    }
    
    @Override
    public void setMoistness(final int moistness) {
        this.getHandle().setMoisntessLevel(moistness);
    }
    
    @Override
    public void setHasFish(final boolean hasFish) {
        this.getHandle().setGotFish(hasFish);
    }
    
    @Override
    public boolean hasFish() {
        return this.getHandle().gotFish();
    }
    
    @Override
    public Location getTreasureLocation() {
        return Optionull.map(this.getHandle().treasurePos, pos -> CraftLocation.toBukkit(pos, this.getHandle().level()));
    }
    
    @Override
    public void setTreasureLocation(final Location location) {
        this.getHandle().treasurePos = ((location == null) ? null : CraftLocation.toBlockPosition(location));
    }
}
