// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import java.util.List;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.ArrayList;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import java.util.function.ToIntFunction;

class OozingMobEffect extends MobEffect
{
    private static final int RADIUS_TO_CHECK_SLIMES = 2;
    public static final int SLIME_SIZE = 2;
    private final ToIntFunction<RandomSource> spawnedCount;
    
    protected OozingMobEffect(final MobEffectCategory category, final int color, final ToIntFunction<RandomSource> spawnedCount) {
        super(category, color, ParticleTypes.ITEM_SLIME);
        this.spawnedCount = spawnedCount;
    }
    
    @VisibleForTesting
    protected static int numberOfSlimesToSpawn(final int maxEntityCramming, final NearbySlimes nearbySlimes, final int spawnCount) {
        return (maxEntityCramming < 1) ? spawnCount : Mth.clamp(0, maxEntityCramming - nearbySlimes.count(maxEntityCramming), spawnCount);
    }
    
    @Override
    public void onMobRemoved(final ServerLevel level, final LivingEntity entity, final int amplifier, final Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.KILLED) {
            final int i = this.spawnedCount.applyAsInt(entity.getRandom());
            final int i2 = level.getGameRules().get(GameRules.MAX_ENTITY_CRAMMING);
            for (int i3 = numberOfSlimesToSpawn(i2, NearbySlimes.closeTo(entity), i), i4 = 0; i4 < i3; ++i4) {
                this.spawnSlimeOffspring(entity.level(), entity.getX(), entity.getY() + 0.5, entity.getZ());
            }
        }
    }
    
    private void spawnSlimeOffspring(final Level level, final double x, final double y, final double z) {
        final Slime slime = EntityType.SLIME.create(level, EntitySpawnReason.TRIGGERED);
        if (slime != null) {
            slime.setSize(2, true);
            slime.snapTo(x, y, z, level.getRandom().nextFloat() * 360.0f, 0.0f);
            level.addFreshEntity(slime, CreatureSpawnEvent.SpawnReason.POTION_EFFECT);
        }
    }
    
    @FunctionalInterface
    protected interface NearbySlimes
    {
        int count(final int p0);
        
        default NearbySlimes closeTo(final LivingEntity entity) {
            return maxEntityCramming -> {
                final ArrayList list = new ArrayList();
                entity.level().getEntities((EntityTypeTest<Entity, Entity>)EntityType.SLIME, entity.getBoundingBox().inflate(2.0), slime -> slime != entity, list, maxEntityCramming);
                return list.size();
            };
        }
    }
}
