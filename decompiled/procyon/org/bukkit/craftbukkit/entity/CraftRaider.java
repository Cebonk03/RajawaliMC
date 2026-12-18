// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.Block;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.CraftRaid;
import org.bukkit.Raid;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Raider;

public abstract class CraftRaider extends CraftMonster implements Raider
{
    public CraftRaider(final CraftServer server, final net.minecraft.world.entity.raid.Raider entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.raid.Raider getHandle() {
        return (net.minecraft.world.entity.raid.Raider)super.entity;
    }
    
    @Override
    public void setRaid(final Raid raid) {
        this.getHandle().setCurrentRaid((raid != null) ? ((CraftRaid)raid).getHandle() : null);
    }
    
    @Override
    public Raid getRaid() {
        return (this.getHandle().getCurrentRaid() == null) ? null : new CraftRaid(this.getHandle().getCurrentRaid(), this.getHandle().level());
    }
    
    @Override
    public void setWave(final int wave) {
        Preconditions.checkArgument(wave >= 0, (Object)"wave must be >= 0");
        this.getHandle().setWave(wave);
    }
    
    @Override
    public int getWave() {
        return this.getHandle().getWave();
    }
    
    @Override
    public Block getPatrolTarget() {
        return (this.getHandle().getPatrolTarget() == null) ? null : CraftBlock.at(this.getHandle().level(), this.getHandle().getPatrolTarget());
    }
    
    @Override
    public void setPatrolTarget(final Block block) {
        if (block == null) {
            this.getHandle().setPatrolTarget(null);
        }
        else {
            Preconditions.checkArgument(block.getWorld().equals(this.getWorld()), (Object)"Block must be in same world");
            this.getHandle().setPatrolTarget(((CraftBlock)block).getPosition());
        }
    }
    
    @Override
    public boolean isPatrolLeader() {
        return this.getHandle().isPatrolLeader();
    }
    
    @Override
    public void setPatrolLeader(final boolean leader) {
        this.getHandle().setPatrolLeader(leader);
    }
    
    @Override
    public boolean isCanJoinRaid() {
        return this.getHandle().canJoinRaid();
    }
    
    @Override
    public void setCanJoinRaid(final boolean join) {
        this.getHandle().setCanJoinRaid(join);
    }
    
    @Override
    public boolean isCelebrating() {
        return this.getHandle().isCelebrating();
    }
    
    @Override
    public void setCelebrating(final boolean celebrating) {
        this.getHandle().setCelebrating(celebrating);
    }
    
    @Override
    public int getTicksOutsideRaid() {
        return this.getHandle().getTicksOutsideRaid();
    }
    
    @Override
    public void setTicksOutsideRaid(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks must be >= 0");
        this.getHandle().setTicksOutsideRaid(ticks);
    }
    
    @Override
    public Sound getCelebrationSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getCelebrateSound());
    }
}
