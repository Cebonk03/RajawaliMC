// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.damagesource.DamageSource;
import java.util.stream.Stream;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.item.HoneycombItem;
import com.google.common.collect.BiMap;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.Vec3;
import java.util.Iterator;
import java.util.List;
import java.util.Collection;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.sounds.SoundSource;
import com.google.common.collect.Sets;
import net.minecraft.world.level.Level;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;

public class LightningBolt extends Entity
{
    private static final int START_LIFE = 2;
    private static final double DAMAGE_RADIUS = 3.0;
    private static final double DETECTION_RADIUS = 15.0;
    public int life;
    public long seed;
    public int flashes;
    public boolean visualOnly;
    private ServerPlayer cause;
    private final Set<Entity> hitEntities;
    private int blocksSetOnFire;
    public boolean isEffect;
    
    public LightningBolt(final EntityType<? extends LightningBolt> type, final Level level) {
        super(type, level);
        this.hitEntities = (Set<Entity>)Sets.newHashSet();
        this.life = 2;
        this.seed = super.random.nextLong();
        this.flashes = super.random.nextInt(3) + 1;
    }
    
    public void setVisualOnly(final boolean visualOnly) {
        this.visualOnly = visualOnly;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.WEATHER;
    }
    
    public ServerPlayer getCause() {
        return this.cause;
    }
    
    public void setCause(final ServerPlayer cause) {
        this.cause = cause;
    }
    
    private void powerLightningRod() {
        final BlockPos strikePosition = this.getStrikePosition();
        final BlockState blockState = this.level().getBlockState(strikePosition);
        final Block block = blockState.getBlock();
        if (block instanceof final LightningRodBlock lightningRodBlock) {
            lightningRodBlock.onLightningStrike(blockState, this.level(), strikePosition);
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        if (!this.isEffect && this.life == 2) {
            if (this.level().isClientSide()) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 10000.0f, 0.8f + super.random.nextFloat() * 0.2f, false);
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2.0f, 0.5f + super.random.nextFloat() * 0.2f, false);
            }
            else {
                final Difficulty difficulty = this.level().getDifficulty();
                if (difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) {
                    this.spawnFire(4);
                }
                this.powerLightningRod();
                clearCopperOnLightningStrike(this.level(), this.getStrikePosition(), this);
                this.gameEvent(GameEvent.LIGHTNING_STRIKE);
            }
        }
        --this.life;
        if (this.life < 0) {
            if (this.flashes == 0) {
                if (this.level() instanceof ServerLevel) {
                    final List<Entity> entities = this.level().getEntities(this, new AABB(this.getX() - 15.0, this.getY() - 15.0, this.getZ() - 15.0, this.getX() + 15.0, this.getY() + 6.0 + 15.0, this.getZ() + 15.0), entity1 -> entity1.isAlive() && !this.hitEntities.contains(entity1));
                    for (final ServerPlayer serverPlayer : ((ServerLevel)this.level()).getPlayers(player -> player.distanceTo(this) < 256.0f)) {
                        CriteriaTriggers.LIGHTNING_STRIKE.trigger(serverPlayer, this, entities);
                    }
                }
                this.discard(EntityRemoveEvent.Cause.DESPAWN);
            }
            else if (this.life < -super.random.nextInt(10)) {
                --this.flashes;
                this.life = 1;
                this.seed = super.random.nextLong();
                this.spawnFire(0);
            }
        }
        if (this.life >= 0 && !this.isEffect) {
            if (!(this.level() instanceof ServerLevel)) {
                this.level().setSkyFlashTime(2);
            }
            else if (!this.visualOnly && !this.isEffect) {
                final List<Entity> entities = this.level().getEntities(this, new AABB(this.getX() - 3.0, this.getY() - 3.0, this.getZ() - 3.0, this.getX() + 3.0, this.getY() + 6.0 + 3.0, this.getZ() + 3.0), Entity::isAlive);
                for (final Entity entity : entities) {
                    entity.thunderHit((ServerLevel)this.level(), this);
                }
                this.hitEntities.addAll(entities);
                if (this.cause != null) {
                    CriteriaTriggers.CHANNELED_LIGHTNING.trigger(this.cause, entities);
                }
            }
        }
    }
    
    private BlockPos getStrikePosition() {
        final Vec3 vec3 = this.position();
        return BlockPos.containing(vec3.x, vec3.y - 1.0E-6, vec3.z);
    }
    
    private void spawnFire(final int extraIgnitions) {
        if (!this.visualOnly && !this.isEffect) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                final BlockPos var7 = this.blockPosition();
                if (serverLevel.canSpreadFireAround(var7)) {
                    BlockState state = BaseFireBlock.getState(serverLevel, var7);
                    if (serverLevel.getBlockState(var7).isAir() && state.canSurvive(serverLevel, var7) && !CraftEventFactory.callBlockIgniteEvent(this.level(), var7, this).isCancelled()) {
                        serverLevel.setBlockAndUpdate(var7, state);
                        ++this.blocksSetOnFire;
                    }
                    for (int i = 0; i < extraIgnitions; ++i) {
                        final BlockPos blockPos1 = var7.offset(super.random.nextInt(3) - 1, super.random.nextInt(3) - 1, super.random.nextInt(3) - 1);
                        state = BaseFireBlock.getState(serverLevel, blockPos1);
                        if (serverLevel.getBlockState(blockPos1).isAir() && state.canSurvive(serverLevel, blockPos1) && !CraftEventFactory.callBlockIgniteEvent(this.level(), blockPos1, this).isCancelled()) {
                            serverLevel.setBlockAndUpdate(blockPos1, state);
                            ++this.blocksSetOnFire;
                        }
                    }
                }
            }
        }
    }
    
    private static void clearCopperOnLightningStrike(final Level level, final BlockPos pos, final Entity lightning) {
        final BlockState blockState = level.getBlockState(pos);
        final boolean flag = HoneycombItem.WAX_OFF_BY_BLOCK.get().get(blockState.getBlock()) != null;
        final boolean flag2 = blockState.getBlock() instanceof WeatheringCopper;
        if (flag2 || flag) {
            if (flag2) {
                final BlockState newBlockState = WeatheringCopper.getFirst(level.getBlockState(pos));
                if (CraftEventFactory.callEntityChangeBlockEvent(lightning, pos, newBlockState)) {
                    level.setBlockAndUpdate(pos, newBlockState);
                }
            }
            final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
            for (int i = level.random.nextInt(3) + 3, i2 = 0; i2 < i; ++i2) {
                final int i3 = level.random.nextInt(8) + 1;
                randomWalkCleaningCopper(level, pos, mutableBlockPos, i3, lightning);
            }
        }
    }
    
    private static void randomWalkCleaningCopper(final Level level, final BlockPos pos, final BlockPos.MutableBlockPos mutable, final int steps, final Entity lightning) {
        mutable.set(pos);
        for (int i = 0; i < steps; ++i) {
            final Optional<BlockPos> optional = randomStepCleaningCopper(level, mutable, lightning);
            if (optional.isEmpty()) {
                break;
            }
            mutable.set(optional.get());
        }
    }
    
    private static Optional<BlockPos> randomStepCleaningCopper(final Level level, final BlockPos pos, final Entity lightning) {
        for (final BlockPos blockPos : BlockPos.randomInCube(level.random, 10, pos, 1)) {
            final BlockState blockState = level.getBlockState(blockPos);
            if (blockState.getBlock() instanceof WeatheringCopper) {
                WeatheringCopper.getPrevious(blockState).ifPresent(blockState1 -> {
                    if (CraftEventFactory.callEntityChangeBlockEvent(lightning, blockPos, blockState1)) {
                        level.setBlockAndUpdate(blockPos, blockState1);
                    }
                    return;
                });
                level.levelEvent(3002, blockPos, -1);
                return Optional.of(blockPos);
            }
        }
        return Optional.empty();
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        final double d = 64.0 * getViewScale();
        return distance < d * d;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
    }
    
    public int getBlocksSetOnFire() {
        return this.blocksSetOnFire;
    }
    
    public Stream<Entity> getHitEntities() {
        return this.hitEntities.stream().filter(Entity::isAlive);
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
}
