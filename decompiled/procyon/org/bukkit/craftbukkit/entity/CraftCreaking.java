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
import net.minecraft.world.entity.monster.Enemy;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Player;
import net.minecraft.Optionull;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Creaking;

@NullMarked
public class CraftCreaking extends CraftMonster implements Creaking
{
    public CraftCreaking(final CraftServer server, final net.minecraft.world.entity.monster.creaking.Creaking entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.creaking.Creaking getHandle() {
        return (net.minecraft.world.entity.monster.creaking.Creaking)super.entity;
    }
    
    @Override
    public Location getHome() {
        return Optionull.map(this.getHandle().getHomePos(), pos -> CraftLocation.toBukkit(pos, this.getHandle().level()));
    }
    
    @Override
    public void activate(final Player player) {
        Preconditions.checkArgument(player != null, (Object)"player cannot be null");
        this.getHandle().activate(((CraftPlayer)player).getHandle());
    }
    
    @Override
    public void deactivate() {
        this.getHandle().deactivate();
    }
    
    @Override
    public boolean isActive() {
        return this.getHandle().isActive();
    }
}
