// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.fish;

import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import java.util.stream.Stream;
import net.minecraft.world.entity.Entity;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.FollowFlockLeaderGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public abstract class AbstractSchoolingFish extends AbstractFish
{
    public AbstractSchoolingFish leader;
    public int schoolSize;
    
    public AbstractSchoolingFish(final EntityType<? extends AbstractSchoolingFish> type, final Level level) {
        super(type, level);
        this.schoolSize = 1;
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(5, new FollowFlockLeaderGoal(this));
    }
    
    @Override
    public int getMaxSpawnClusterSize() {
        return this.getMaxSchoolSize();
    }
    
    public int getMaxSchoolSize() {
        return super.getMaxSpawnClusterSize();
    }
    
    @Override
    protected boolean canRandomSwim() {
        return !this.isFollower();
    }
    
    public boolean isFollower() {
        return this.leader != null && this.leader.isAlive();
    }
    
    public AbstractSchoolingFish startFollowing(final AbstractSchoolingFish leader) {
        (this.leader = leader).addFollower();
        return leader;
    }
    
    public void stopFollowing() {
        if (this.leader == null) {
            return;
        }
        this.leader.removeFollower();
        this.leader = null;
    }
    
    private void addFollower() {
        ++this.schoolSize;
    }
    
    private void removeFollower() {
        --this.schoolSize;
    }
    
    public boolean canBeFollowed() {
        return this.hasFollowers() && this.schoolSize < this.getMaxSchoolSize();
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.hasFollowers() && this.level().random.nextInt(200) == 1) {
            final List<? extends AbstractFish> entitiesOfClass = this.level().getEntitiesOfClass((Class<? extends AbstractFish>)this.getClass(), this.getBoundingBox().inflate(8.0, 8.0, 8.0));
            if (entitiesOfClass.size() <= 1) {
                this.schoolSize = 1;
            }
        }
    }
    
    public boolean hasFollowers() {
        return this.schoolSize > 1;
    }
    
    public boolean inRangeOfLeader() {
        return this.distanceToSqr(this.leader) <= 121.0;
    }
    
    public void pathToLeader() {
        if (this.isFollower()) {
            this.getNavigation().moveTo(this.leader, 1.0);
        }
    }
    
    public void addFollowers(final Stream<? extends AbstractSchoolingFish> followers) {
        followers.limit(this.getMaxSchoolSize() - this.schoolSize).filter(fish -> fish != this).forEach(follower -> follower.startFollowing(this));
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        if (spawnGroupData == null) {
            spawnGroupData = new SchoolSpawnGroupData(this);
        }
        else {
            this.startFollowing(((SchoolSpawnGroupData)spawnGroupData).leader);
        }
        return spawnGroupData;
    }
    
    public static class SchoolSpawnGroupData implements SpawnGroupData
    {
        public final AbstractSchoolingFish leader;
        
        public SchoolSpawnGroupData(final AbstractSchoolingFish leader) {
            this.leader = leader;
        }
    }
}
