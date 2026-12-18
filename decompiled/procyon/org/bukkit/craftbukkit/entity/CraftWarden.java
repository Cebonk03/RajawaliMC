// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.WardenAi;
import net.minecraft.core.BlockPos;
import org.bukkit.Location;
import java.util.function.Function;
import org.bukkit.entity.LivingEntity;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Warden;

public class CraftWarden extends CraftMonster implements Warden
{
    public CraftWarden(final CraftServer server, final net.minecraft.world.entity.monster.warden.Warden entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.warden.Warden getHandle() {
        return (net.minecraft.world.entity.monster.warden.Warden)super.entity;
    }
    
    @Override
    public int getAnger() {
        return this.getHandle().getAngerManagement().getActiveAnger(this.getHandle().getTarget());
    }
    
    @Override
    public int getAnger(final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        return this.getHandle().getAngerManagement().getActiveAnger(((CraftEntity)entity).getHandle());
    }
    
    @Override
    public int getHighestAnger() {
        return this.getHandle().getAngerManagement().getActiveAnger(null);
    }
    
    @Override
    public void increaseAnger(final Entity entity, final int increase) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        this.getHandle().getAngerManagement().increaseAnger(((CraftEntity)entity).getHandle(), increase);
    }
    
    @Override
    public void setAnger(final Entity entity, final int anger) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        this.getHandle().clearAnger(((CraftEntity)entity).getHandle());
        this.getHandle().getAngerManagement().increaseAnger(((CraftEntity)entity).getHandle(), anger);
    }
    
    @Override
    public void clearAnger(final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        this.getHandle().clearAnger(((CraftEntity)entity).getHandle());
    }
    
    @Override
    public LivingEntity getEntityAngryAt() {
        return this.getHandle().getEntityAngryAt().map((Function<? super net.minecraft.world.entity.LivingEntity, ? extends LivingEntity>)net.minecraft.world.entity.Entity::getBukkitEntity).orElse(null);
    }
    
    @Override
    public void setDisturbanceLocation(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        WardenAi.setDisturbanceLocation(this.getHandle(), BlockPos.containing(location.getX(), location.getY(), location.getZ()));
    }
    
    @Override
    public AngerLevel getAngerLevel() {
        return switch (this.getHandle().getAngerLevel()) {
            default -> throw new MatchException(null, null);
            case CALM -> AngerLevel.CALM;
            case AGITATED -> AngerLevel.AGITATED;
            case ANGRY -> AngerLevel.ANGRY;
        };
    }
    
    @Override
    public void setCanApplyDarkness(final boolean canApplyDarkness) {
        this.getHandle().setCanApplyDarkness(canApplyDarkness);
    }
    
    @Override
    public boolean canApplyDarkness() {
        return this.getHandle().canApplyDarkness();
    }
}
