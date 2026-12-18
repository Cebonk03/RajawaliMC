// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import java.util.function.Predicate;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;

public abstract class Monster extends PathfinderMob implements Enemy
{
    protected Monster(final EntityType<? extends Monster> type, final Level level) {
        super(type, level);
        super.xpReward = 5;
        super.ticksToSkip = 2;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
    
    @Override
    public void aiStep() {
        this.updateSwingTime();
        this.updateNoActionTime();
        super.aiStep();
    }
    
    protected void updateNoActionTime() {
        if (UniverseConfig.disableMonsterNoActionTimeLightChecks) {
            ++super.noActionTime;
            return;
        }
        final float lightLevelDependentMagicValue = this.getLightLevelDependentMagicValue();
        if (lightLevelDependentMagicValue > 0.5f) {
            super.noActionTime += 2;
        }
    }
    
    @Override
    public SoundEvent getSwimSound() {
        return SoundEvents.HOSTILE_SWIM;
    }
    
    @Override
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.HOSTILE_SPLASH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.HOSTILE_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.HOSTILE_DEATH;
    }
    
    @Override
    public Fallsounds getFallSounds() {
        return new Fallsounds(SoundEvents.HOSTILE_SMALL_FALL, SoundEvents.HOSTILE_BIG_FALL);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return -level.getPathfindingCostFromLightLevels(pos);
    }
    
    public static boolean isDarkEnoughToSpawn(final ServerLevelAccessor level, final BlockPos pos, final RandomSource random) {
        if (level.getBrightness(LightLayer.SKY, pos) > random.nextInt(32)) {
            return false;
        }
        final DimensionType dimensionType = level.dimensionType();
        final int i = level.getLevel().paperConfig().entities.spawning.monsterSpawnMaxLightLevel.or(dimensionType.monsterSpawnBlockLightLimit());
        if (i < 15 && level.getBrightness(LightLayer.BLOCK, pos) > i) {
            return false;
        }
        final int i2 = level.getLevel().isThundering() ? level.getMaxLocalRawBrightness(pos, 10) : level.getMaxLocalRawBrightness(pos);
        return i2 <= dimensionType.monsterSpawnLightTest().sample(random);
    }
    
    public static boolean checkMonsterSpawnRules(final EntityType<? extends Mob> entityType, final ServerLevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && (EntitySpawnReason.ignoresLightRequirements(spawnReason) || isDarkEnoughToSpawn(level, pos, random)) && Mob.checkMobSpawnRules(entityType, level, spawnReason, pos, random);
    }
    
    public static boolean checkAnyLightMonsterSpawnRules(final EntityType<? extends Monster> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && Mob.checkMobSpawnRules(entityType, level, spawnReason, pos, random);
    }
    
    public static boolean checkSurfaceMonstersSpawnRules(final EntityType<? extends Mob> entityType, final ServerLevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return checkMonsterSpawnRules(entityType, level, spawnReason, pos, random) && (EntitySpawnReason.isSpawner(spawnReason) || level.canSeeSky(pos));
    }
    
    public static AttributeSupplier.Builder createMonsterAttributes() {
        return Mob.createMobAttributes().add(Attributes.ATTACK_DAMAGE);
    }
    
    @Override
    public boolean shouldDropExperience() {
        return true;
    }
    
    @Override
    protected boolean shouldDropLoot(final ServerLevel level) {
        return level.getGameRules().get(GameRules.MOB_DROPS);
    }
    
    public boolean isPreventingPlayerRest(final ServerLevel level, final Player player) {
        return true;
    }
    
    @Override
    public ItemStack getProjectile(final ItemStack shootable) {
        if (shootable.getItem() instanceof final ProjectileWeaponItem projectileWeaponItem) {
            final Predicate<ItemStack> supportedHeldProjectiles = projectileWeaponItem.getSupportedHeldProjectiles();
            final ItemStack heldProjectile = ProjectileWeaponItem.getHeldProjectile(this, supportedHeldProjectiles);
            return heldProjectile.isEmpty() ? new ItemStack(Items.ARROW) : heldProjectile;
        }
        return ItemStack.EMPTY;
    }
}
