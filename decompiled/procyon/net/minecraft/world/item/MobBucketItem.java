// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;

public class MobBucketItem extends BucketItem
{
    private final EntityType<? extends Mob> type;
    private final SoundEvent emptySound;
    
    public MobBucketItem(final EntityType<? extends Mob> type, final Fluid content, final SoundEvent emptySound, final Properties properties) {
        super(content, properties);
        this.type = type;
        this.emptySound = emptySound;
    }
    
    @Override
    public void checkExtraContent(final LivingEntity entity, final Level level, final ItemStack stack, final BlockPos pos) {
        if (level instanceof final ServerLevel serverLevel) {
            this.spawn(serverLevel, stack, pos);
            level.gameEvent(entity, GameEvent.ENTITY_PLACE, pos);
        }
    }
    
    @Override
    protected void playEmptySound(final LivingEntity entity, final LevelAccessor level, final BlockPos pos) {
        level.playSound(entity, pos, this.emptySound, SoundSource.NEUTRAL, 1.0f, 1.0f);
    }
    
    private void spawn(final ServerLevel level, final ItemStack bucketedMobStack, final BlockPos pos) {
        final Mob mob = (Mob)this.type.create(level, EntityType.createDefaultStackConfig(level, bucketedMobStack, null), pos, EntitySpawnReason.BUCKET, true, false);
        if (mob instanceof final Bucketable bucketable) {
            final CustomData customData = bucketedMobStack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
            bucketable.loadFromBucketTag(customData.copyTag());
            bucketable.setFromBucket(true);
        }
        if (mob != null) {
            level.addFreshEntityWithPassengers(mob, CreatureSpawnEvent.SpawnReason.BUCKET);
            mob.playAmbientSound();
        }
    }
}
