// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.monster.Enemy;
import java.util.Objects;
import net.minecraft.world.level.LevelAccessor;
import java.util.Iterator;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.google.common.collect.Lists;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.world.level.block.Block;

public class ConduitBlockEntity extends BlockEntity
{
    private static final int BLOCK_REFRESH_RATE = 2;
    private static final int EFFECT_DURATION = 13;
    private static final float ROTATION_SPEED = -0.0375f;
    private static final int MIN_ACTIVE_SIZE = 16;
    public static final int MIN_KILL_SIZE = 42;
    private static final int KILL_RANGE = 8;
    private static final Block[] VALID_BLOCKS;
    public int tickCount;
    private float activeRotation;
    private boolean isActive;
    private boolean isHunting;
    public final List<BlockPos> effectBlocks;
    public EntityReference<LivingEntity> destroyTarget;
    private long nextAmbientSoundActivation;
    
    public ConduitBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.CONDUIT, pos, blockState);
        this.effectBlocks = (List<BlockPos>)Lists.newArrayList();
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.destroyTarget = EntityReference.read(input, "Target");
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        EntityReference.store(this.destroyTarget, output, "Target");
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final ConduitBlockEntity blockEntity) {
        ++blockEntity.tickCount;
        final long gameTime = level.getGameTime();
        final List<BlockPos> list = blockEntity.effectBlocks;
        if (gameTime % 40L == 0L) {
            blockEntity.isActive = updateShape(level, pos, list);
            updateHunting(blockEntity, list);
        }
        final LivingEntity livingEntity = EntityReference.getLivingEntity(blockEntity.destroyTarget, level);
        animationTick(level, pos, list, livingEntity, blockEntity.tickCount);
        if (blockEntity.isActive()) {
            ++blockEntity.activeRotation;
        }
    }
    
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final ConduitBlockEntity blockEntity) {
        ++blockEntity.tickCount;
        final long gameTime = level.getGameTime();
        final List<BlockPos> list = blockEntity.effectBlocks;
        if (gameTime % 40L == 0L) {
            final boolean flag = updateShape(level, pos, list);
            if (flag != blockEntity.isActive) {
                final SoundEvent soundEvent = flag ? SoundEvents.CONDUIT_ACTIVATE : SoundEvents.CONDUIT_DEACTIVATE;
                level.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            blockEntity.isActive = flag;
            updateHunting(blockEntity, list);
            if (flag) {
                applyEffects(level, pos, list);
                updateAndAttackTarget((ServerLevel)level, pos, state, blockEntity, list.size() >= 42);
            }
        }
        if (blockEntity.isActive()) {
            if (gameTime % 80L == 0L) {
                level.playSound(null, pos, SoundEvents.CONDUIT_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            if (gameTime > blockEntity.nextAmbientSoundActivation) {
                blockEntity.nextAmbientSoundActivation = gameTime + 60L + level.getRandom().nextInt(40);
                level.playSound(null, pos, SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
    }
    
    private static void updateHunting(final ConduitBlockEntity blockEntity, final List<BlockPos> positions) {
        blockEntity.setHunting(positions.size() >= 42);
    }
    
    private static boolean updateShape(final Level level, final BlockPos pos, final List<BlockPos> positions) {
        positions.clear();
        for (int i = -1; i <= 1; ++i) {
            for (int i2 = -1; i2 <= 1; ++i2) {
                for (int i3 = -1; i3 <= 1; ++i3) {
                    final BlockPos blockPos = pos.offset(i, i2, i3);
                    if (!level.isWaterAt(blockPos)) {
                        return false;
                    }
                }
            }
        }
        for (int i = -2; i <= 2; ++i) {
            for (int i2 = -2; i2 <= 2; ++i2) {
                for (int i2x = -2; i2x <= 2; ++i2x) {
                    final int abs = Math.abs(i);
                    final int abs2 = Math.abs(i2);
                    final int abs3 = Math.abs(i2x);
                    if ((abs > 1 || abs2 > 1 || abs3 > 1) && ((i == 0 && (abs2 == 2 || abs3 == 2)) || (i2 == 0 && (abs == 2 || abs3 == 2)) || (i2x == 0 && (abs == 2 || abs2 == 2)))) {
                        final BlockPos blockPos2 = pos.offset(i, i2, i2x);
                        final BlockState blockState = level.getBlockState(blockPos2);
                        for (final Block block : ConduitBlockEntity.VALID_BLOCKS) {
                            if (blockState.is(block)) {
                                positions.add(blockPos2);
                            }
                        }
                    }
                }
            }
        }
        return positions.size() >= 16;
    }
    
    private static void applyEffects(final Level level, final BlockPos pos, final List<BlockPos> positions) {
        applyEffects(level, pos, getRange(positions));
    }
    
    public static int getRange(final List<BlockPos> positions) {
        final int size = positions.size();
        final int i = size / 7 * 16;
        return i;
    }
    
    private static void applyEffects(final Level level, final BlockPos pos, final int i) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        final AABB aabb = new AABB(x, y, z, x + 1, y + 1, z + 1).inflate(i).expandTowards(0.0, level.getHeight(), 0.0);
        final List<Player> entitiesOfClass = level.getEntitiesOfClass(Player.class, aabb);
        if (!entitiesOfClass.isEmpty()) {
            for (final Player player : entitiesOfClass) {
                if (pos.closerThan(player.blockPosition(), i) && player.isInWaterOrRain()) {
                    player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, true), EntityPotionEffectEvent.Cause.CONDUIT);
                }
            }
        }
    }
    
    private static void updateAndAttackTarget(final ServerLevel level, final BlockPos pos, final BlockState state, final ConduitBlockEntity blockEntity, final boolean canDestroy) {
        updateAndAttackTarget(level, pos, state, blockEntity, canDestroy, true);
    }
    
    public static void updateAndAttackTarget(final ServerLevel level, final BlockPos pos, final BlockState state, final ConduitBlockEntity blockEntity, final boolean canDestroy, final boolean damageTarget) {
        final EntityReference<LivingEntity> entityReference = updateDestroyTarget(blockEntity.destroyTarget, level, pos, canDestroy);
        final LivingEntity livingEntity = EntityReference.getLivingEntity(entityReference, level);
        if (damageTarget && livingEntity != null && livingEntity.hurtServer(level, level.damageSources().magic().eventBlockDamager(level, pos), 4.0f)) {
            level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        if (!Objects.equals(entityReference, blockEntity.destroyTarget)) {
            blockEntity.destroyTarget = entityReference;
            level.sendBlockUpdated(pos, state, state, 2);
        }
    }
    
    public static EntityReference<LivingEntity> updateDestroyTarget(final EntityReference<LivingEntity> destroyTarget, final ServerLevel level, final BlockPos pos, final boolean canDestroy) {
        if (!canDestroy) {
            return null;
        }
        if (destroyTarget == null) {
            return selectNewTarget(level, pos);
        }
        final LivingEntity livingEntity = EntityReference.getLivingEntity(destroyTarget, level);
        return (livingEntity != null && livingEntity.isAlive() && pos.closerThan(livingEntity.blockPosition(), 8.0)) ? destroyTarget : null;
    }
    
    private static EntityReference<LivingEntity> selectNewTarget(final ServerLevel level, final BlockPos pos) {
        final List<LivingEntity> entitiesOfClass = level.getEntitiesOfClass(LivingEntity.class, getDestroyRangeAABB(pos), livingEntity -> livingEntity instanceof Enemy && livingEntity.isInWaterOrRain());
        return entitiesOfClass.isEmpty() ? null : EntityReference.of((LivingEntity)Util.getRandom((List<T>)entitiesOfClass, level.random));
    }
    
    public static AABB getDestroyRangeAABB(final BlockPos pos) {
        return new AABB(pos).inflate(8.0);
    }
    
    private static void animationTick(final Level level, final BlockPos pos, final List<BlockPos> positions, final Entity entity, final int tickCount) {
        final RandomSource randomSource = level.random;
        double d = Mth.sin((tickCount + 35) * 0.1f) / 2.0f + 0.5f;
        d = (d * d + d) * 0.30000001192092896;
        final Vec3 vec3 = new Vec3(pos.getX() + 0.5, pos.getY() + 1.5 + d, pos.getZ() + 0.5);
        for (final BlockPos blockPos : positions) {
            if (randomSource.nextInt(50) == 0) {
                final BlockPos blockPos2 = blockPos.subtract(pos);
                final float f = -0.5f + randomSource.nextFloat() + blockPos2.getX();
                final float f2 = -2.0f + randomSource.nextFloat() + blockPos2.getY();
                final float f3 = -0.5f + randomSource.nextFloat() + blockPos2.getZ();
                level.addParticle(ParticleTypes.NAUTILUS, vec3.x, vec3.y, vec3.z, f, f2, f3);
            }
        }
        if (entity != null) {
            final Vec3 vec4 = new Vec3(entity.getX(), entity.getEyeY(), entity.getZ());
            final float f4 = (-0.5f + randomSource.nextFloat()) * (3.0f + entity.getBbWidth());
            final float f5 = -1.0f + randomSource.nextFloat() * entity.getBbHeight();
            final float f = (-0.5f + randomSource.nextFloat()) * (3.0f + entity.getBbWidth());
            final Vec3 vec5 = new Vec3(f4, f5, f);
            level.addParticle(ParticleTypes.NAUTILUS, vec4.x, vec4.y, vec4.z, vec5.x, vec5.y, vec5.z);
        }
    }
    
    public boolean isActive() {
        return this.isActive;
    }
    
    public boolean isHunting() {
        return this.isHunting;
    }
    
    private void setHunting(final boolean isHunting) {
        this.isHunting = isHunting;
    }
    
    public float getActiveRotation(final float partialTick) {
        return (this.activeRotation + partialTick) * -0.0375f;
    }
    
    static {
        VALID_BLOCKS = new Block[] { Blocks.PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.SEA_LANTERN, Blocks.DARK_PRISMARINE };
    }
}
