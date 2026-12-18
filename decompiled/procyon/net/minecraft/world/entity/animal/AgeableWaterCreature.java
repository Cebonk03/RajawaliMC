// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.AgeableMob;

public abstract class AgeableWaterCreature extends AgeableMob
{
    protected AgeableWaterCreature(final EntityType<? extends AgeableWaterCreature> type, final Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0f);
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }
    
    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }
    
    public int getBaseExperienceReward(final ServerLevel level) {
        return 1 + super.random.nextInt(3);
    }
    
    protected void handleAirSupply(final int airSupply) {
        if (this.isAlive() && !this.isInWater()) {
            this.setAirSupply(airSupply - 1);
            if (this.shouldTakeDrowningDamage()) {
                this.setAirSupply(0);
                this.hurt(this.damageSources().drown(), 2.0f);
            }
        }
        else {
            this.setAirSupply(300);
        }
    }
    
    @Override
    public void baseTick() {
        final int airSupply = this.getAirSupply();
        super.baseTick();
        this.handleAirSupply(airSupply);
    }
    
    @Override
    public boolean isPushedByFluid() {
        return false;
    }
    
    @Override
    public boolean canBeLeashed() {
        return false;
    }
    
    public static boolean checkSurfaceAgeableWaterCreatureSpawnRules(final EntityType<? extends AgeableWaterCreature> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        int seaLevel = level.getSeaLevel();
        int i = seaLevel - 13;
        seaLevel = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.maximum.or(seaLevel);
        i = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.minimum.or(i);
        return pos.getY() >= i && pos.getY() <= seaLevel && level.getFluidState(pos.below()).is(FluidTags.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER);
    }
}
