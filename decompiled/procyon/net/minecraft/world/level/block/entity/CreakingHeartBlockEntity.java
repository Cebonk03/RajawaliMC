// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.protocol.Packet;
import java.util.function.Function;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Consumer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.TrailParticleOption;
import java.util.Iterator;
import org.apache.commons.lang3.mutable.Mutable;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Util;
import net.minecraft.core.Direction;
import org.apache.commons.lang3.mutable.MutableObject;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.entity.monster.creaking.Creaking;
import java.util.Optional;

public class CreakingHeartBlockEntity extends BlockEntity
{
    private static final int PLAYER_DETECTION_RANGE = 32;
    public static final int CREAKING_ROAMING_RADIUS = 32;
    private static final int DISTANCE_CREAKING_TOO_FAR = 34;
    private static final int SPAWN_RANGE_XZ = 16;
    private static final int SPAWN_RANGE_Y = 8;
    private static final int ATTEMPTS_PER_SPAWN = 5;
    private static final int UPDATE_TICKS = 20;
    private static final int UPDATE_TICKS_VARIANCE = 5;
    private static final int HURT_CALL_TOTAL_TICKS = 100;
    private static final int NUMBER_OF_HURT_CALLS = 10;
    private static final int HURT_CALL_INTERVAL = 10;
    private static final int HURT_CALL_PARTICLE_TICKS = 50;
    private static final int MAX_DEPTH = 2;
    private static final int MAX_COUNT = 64;
    private static final int TICKS_GRACE_PERIOD = 30;
    private static final Optional<Creaking> NO_CREAKING;
    private Either<Creaking, UUID> creakingInfo;
    private long ticksExisted;
    private int ticker;
    private int emitter;
    private Vec3 emitterTarget;
    private int outputSignal;
    
    public CreakingHeartBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.CREAKING_HEART, pos, blockState);
    }
    
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final CreakingHeartBlockEntity creakingHeart) {
        ++creakingHeart.ticksExisted;
        if (level instanceof final ServerLevel serverLevel) {
            final int i = creakingHeart.computeAnalogOutputSignal();
            if (creakingHeart.outputSignal != i) {
                creakingHeart.outputSignal = i;
                level.updateNeighbourForOutputSignal(pos, Blocks.CREAKING_HEART);
            }
            if (creakingHeart.emitter > 0) {
                if (creakingHeart.emitter > 50) {
                    creakingHeart.emitParticles(serverLevel, 1, true);
                    creakingHeart.emitParticles(serverLevel, 1, false);
                }
                if (creakingHeart.emitter % 10 == 0 && creakingHeart.emitterTarget != null) {
                    creakingHeart.getCreakingProtector().ifPresent(creaking1 -> creakingHeart.emitterTarget = creaking1.getBoundingBox().getCenter());
                    final Vec3 vec3 = Vec3.atCenterOf(pos);
                    final float f = 0.2f + 0.8f * (100 - creakingHeart.emitter) / 100.0f;
                    final Vec3 vec4 = vec3.subtract(creakingHeart.emitterTarget).scale(f).add(creakingHeart.emitterTarget);
                    final BlockPos blockPos = BlockPos.containing(vec4);
                    final float f2 = creakingHeart.emitter / 2.0f / 100.0f + 0.5f;
                    serverLevel.playSound(null, blockPos, SoundEvents.CREAKING_HEART_HURT, SoundSource.BLOCKS, f2, 1.0f);
                }
                --creakingHeart.emitter;
            }
            if (creakingHeart.ticker-- < 0) {
                creakingHeart.ticker = ((creakingHeart.level == null) ? 20 : (creakingHeart.level.random.nextInt(5) + 20));
                final BlockState blockState = updateCreakingState(level, state, pos, creakingHeart);
                if (blockState != state) {
                    level.setBlock(pos, blockState, 3);
                    if (blockState.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.UPROOTED) {
                        return;
                    }
                }
                if (creakingHeart.creakingInfo == null) {
                    if (blockState.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.AWAKE && serverLevel.isSpawningMonsters()) {
                        final Player nearestPlayer = level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 32.0, false);
                        if (nearestPlayer != null) {
                            final Creaking creaking = spawnProtector(serverLevel, creakingHeart);
                            if (creaking != null) {
                                creakingHeart.setCreakingInfo(creaking);
                                creaking.makeSound(SoundEvents.CREAKING_SPAWN);
                                level.playSound(null, creakingHeart.getBlockPos(), SoundEvents.CREAKING_HEART_SPAWN, SoundSource.BLOCKS, 1.0f, 1.0f);
                            }
                        }
                    }
                }
                else {
                    final Optional<Creaking> creakingProtector = creakingHeart.getCreakingProtector();
                    if (creakingProtector.isPresent()) {
                        final Creaking creaking = creakingProtector.get();
                        if ((!level.environmentAttributes().getValue(EnvironmentAttributes.CREAKING_ACTIVE, pos) && !creaking.isPersistenceRequired()) || creakingHeart.distanceToCreaking() > 34.0 || creaking.playerIsStuckInYou()) {
                            creakingHeart.removeProtector(null);
                        }
                    }
                }
            }
        }
    }
    
    private static BlockState updateCreakingState(final Level level, final BlockState state, final BlockPos pos, final CreakingHeartBlockEntity creakingHeart) {
        if (!CreakingHeartBlock.hasRequiredLogs(state, level, pos) && creakingHeart.creakingInfo == null) {
            return ((StateHolder<O, BlockState>)state).setValue(CreakingHeartBlock.STATE, CreakingHeartState.UPROOTED);
        }
        final CreakingHeartState creakingHeartState = level.environmentAttributes().getValue(EnvironmentAttributes.CREAKING_ACTIVE, pos) ? CreakingHeartState.AWAKE : CreakingHeartState.DORMANT;
        return ((StateHolder<O, BlockState>)state).setValue(CreakingHeartBlock.STATE, creakingHeartState);
    }
    
    private double distanceToCreaking() {
        return this.getCreakingProtector().map(creaking -> Math.sqrt(creaking.distanceToSqr(Vec3.atBottomCenterOf(this.getBlockPos())))).orElse(0.0);
    }
    
    private void clearCreakingInfo() {
        this.creakingInfo = null;
        this.setChanged();
    }
    
    public void setCreakingInfo(final Creaking creaking) {
        this.creakingInfo = Either.left(creaking);
        this.setChanged();
    }
    
    public void setCreakingInfo(final UUID creakingUuid) {
        this.creakingInfo = Either.right(creakingUuid);
        this.ticksExisted = 0L;
        this.setChanged();
    }
    
    private Optional<Creaking> getCreakingProtector() {
        if (this.creakingInfo == null) {
            return CreakingHeartBlockEntity.NO_CREAKING;
        }
        if (this.creakingInfo.left().isPresent()) {
            final Creaking creaking = this.creakingInfo.left().get();
            if (!creaking.isRemoved()) {
                return Optional.of(creaking);
            }
            this.setCreakingInfo(creaking.getUUID());
        }
        final Level level = super.level;
        if (level instanceof final ServerLevel serverLevel) {
            if (this.creakingInfo.right().isPresent()) {
                final UUID uuid = this.creakingInfo.right().get();
                final Entity entity = serverLevel.getEntity(uuid);
                if (entity instanceof final Creaking creaking2) {
                    this.setCreakingInfo(creaking2);
                    return Optional.of(creaking2);
                }
                if (this.ticksExisted >= 30L) {
                    this.clearCreakingInfo();
                }
                return CreakingHeartBlockEntity.NO_CREAKING;
            }
        }
        return CreakingHeartBlockEntity.NO_CREAKING;
    }
    
    private static Creaking spawnProtector(final ServerLevel level, final CreakingHeartBlockEntity creakingHeart) {
        final BlockPos blockPos = creakingHeart.getBlockPos();
        final Optional<Creaking> optional = SpawnUtil.trySpawnMob(EntityType.CREAKING, EntitySpawnReason.SPAWNER, level, blockPos, 5, 16, 8, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER_NO_LEAVES, true);
        if (optional.isEmpty()) {
            return null;
        }
        final Creaking creaking = optional.get();
        level.gameEvent(creaking, GameEvent.ENTITY_PLACE, creaking.position());
        level.broadcastEntityEvent(creaking, (byte)60);
        creaking.setTransient(blockPos);
        return creaking;
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    public void creakingHurt() {
        final Creaking orElse = this.getCreakingProtector().orElse(null);
        if (orElse instanceof Creaking) {
            final Creaking creaking = orElse;
            final Level level = super.level;
            if (level instanceof final ServerLevel serverLevel) {
                if (this.emitter <= 0) {
                    this.emitParticles(serverLevel, 20, false);
                    if (this.getBlockState().getValue(CreakingHeartBlock.STATE) == CreakingHeartState.AWAKE) {
                        for (int randomInt = super.level.getRandom().nextIntBetweenInclusive(2, 3), i = 0; i < randomInt; ++i) {
                            this.spreadResin(serverLevel).ifPresent(pos -> {
                                super.level.playSound(null, pos, SoundEvents.RESIN_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
                                super.level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(this.getBlockState()));
                                return;
                            });
                        }
                    }
                    this.emitter = 100;
                    this.emitterTarget = creaking.getBoundingBox().getCenter();
                }
            }
        }
    }
    
    private Optional<BlockPos> spreadResin(final ServerLevel level) {
        final Mutable<BlockPos> mutable = new MutableObject<BlockPos>(null);
        BlockPos.breadthFirstTraversal(super.worldPosition, 2, 64, (pos, output) -> {
            Util.shuffledCopy(Direction.values(), level.random).iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Direction direction = iterator.next();
                final BlockPos blockPos = pos.relative(direction);
                if (level.getBlockState(blockPos).is(BlockTags.PALE_OAK_LOGS)) {
                    output.accept(blockPos);
                }
            }
            return;
        }, pos -> {
            if (!level.getBlockState(pos).is(BlockTags.PALE_OAK_LOGS)) {
                return BlockPos.TraversalNodeStatus.ACCEPT;
            }
            else {
                Util.shuffledCopy(Direction.values(), level.random).iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final Direction direction2 = iterator2.next();
                    final BlockPos blockPos2 = pos.relative(direction2);
                    BlockState blockState = level.getBlockState(blockPos2);
                    final Direction opposite = direction2.getOpposite();
                    if (blockState.isAir()) {
                        blockState = Blocks.RESIN_CLUMP.defaultBlockState();
                    }
                    else if (blockState.is(Blocks.WATER) && blockState.getFluidState().isSource()) {
                        blockState = ((StateHolder<O, BlockState>)Blocks.RESIN_CLUMP.defaultBlockState()).setValue((Property<Comparable>)MultifaceBlock.WATERLOGGED, true);
                    }
                    if (blockState.is(Blocks.RESIN_CLUMP) && !MultifaceBlock.hasFace(blockState, opposite)) {
                        level.setBlock(blockPos2, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)MultifaceBlock.getFaceProperty(opposite), true), 3);
                        mutable.setValue(blockPos2);
                        return BlockPos.TraversalNodeStatus.STOP;
                    }
                }
                return BlockPos.TraversalNodeStatus.ACCEPT;
            }
        });
        return Optional.ofNullable(mutable.get());
    }
    
    private void emitParticles(final ServerLevel level, final int count, final boolean reverseDirection) {
        final Creaking orElse = this.getCreakingProtector().orElse(null);
        if (orElse instanceof Creaking) {
            final Creaking creaking = orElse;
            final int i = reverseDirection ? 16545810 : 6250335;
            final RandomSource randomSource = level.random;
            for (double d = 0.0; d < count; ++d) {
                final AABB boundingBox = creaking.getBoundingBox();
                Vec3 vec3 = boundingBox.getMinPosition().add(randomSource.nextDouble() * boundingBox.getXsize(), randomSource.nextDouble() * boundingBox.getYsize(), randomSource.nextDouble() * boundingBox.getZsize());
                Vec3 vec4 = Vec3.atLowerCornerOf(this.getBlockPos()).add(randomSource.nextDouble(), randomSource.nextDouble(), randomSource.nextDouble());
                if (reverseDirection) {
                    final Vec3 vec5 = vec3;
                    vec3 = vec4;
                    vec4 = vec5;
                }
                final TrailParticleOption trailParticleOption = new TrailParticleOption(vec4, i, randomSource.nextInt(40) + 10);
                level.sendParticles(trailParticleOption, true, true, vec3.x, vec3.y, vec3.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }
    
    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        this.removeProtector(null);
    }
    
    public void removeProtector(final DamageSource damageSource) {
        final Creaking orElse = this.getCreakingProtector().orElse(null);
        if (orElse instanceof Creaking) {
            final Creaking creaking = orElse;
            if (damageSource == null) {
                creaking.tearDown();
            }
            else {
                creaking.creakingDeathEffects(damageSource);
                creaking.setTearingDown();
                creaking.setHealth(0.0f);
            }
            this.clearCreakingInfo();
        }
    }
    
    public boolean isProtector(final Creaking creaking) {
        return this.getCreakingProtector().map(creaking1 -> creaking1 == creaking).orElse(false);
    }
    
    public int getAnalogOutputSignal() {
        return this.outputSignal;
    }
    
    public int computeAnalogOutputSignal() {
        if (this.creakingInfo != null && !this.getCreakingProtector().isEmpty()) {
            final double d = this.distanceToCreaking();
            final double d2 = Math.clamp(d, 0.0, 32.0) / 32.0;
            return 15 - (int)Math.floor(d2 * 15.0);
        }
        return 0;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        input.read("creaking", UUIDUtil.CODEC).ifPresentOrElse(this::setCreakingInfo, this::clearCreakingInfo);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (this.creakingInfo != null) {
            output.store("creaking", UUIDUtil.CODEC, (UUID)this.creakingInfo.map((Function<? super Creaking, ? extends T>)Entity::getUUID, uuid -> uuid));
        }
    }
    
    static {
        NO_CREAKING = Optional.empty();
    }
}
