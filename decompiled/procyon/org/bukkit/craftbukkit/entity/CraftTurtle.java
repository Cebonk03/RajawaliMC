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
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Turtle;

public class CraftTurtle extends CraftAnimals implements Turtle
{
    public CraftTurtle(final CraftServer server, final net.minecraft.world.entity.animal.turtle.Turtle entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.turtle.Turtle getHandle() {
        return (net.minecraft.world.entity.animal.turtle.Turtle)super.entity;
    }
    
    @Override
    public boolean hasEgg() {
        return this.getHandle().hasEgg();
    }
    
    @Override
    public boolean isLayingEgg() {
        return this.getHandle().isLayingEgg();
    }
    
    @Override
    public Location getHome() {
        return CraftLocation.toBukkit(this.getHandle().homePos, this.getHandle().level());
    }
    
    @Override
    public void setHome(final Location location) {
        this.getHandle().homePos = CraftLocation.toBlockPosition(location);
    }
    
    @Override
    public boolean isGoingHome() {
        return this.getHandle().goingHome;
    }
    
    @Override
    public void setHasEgg(final boolean hasEgg) {
        this.getHandle().setHasEgg(hasEgg);
    }
}
