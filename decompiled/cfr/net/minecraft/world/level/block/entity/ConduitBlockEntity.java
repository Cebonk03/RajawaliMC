/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.jspecify.annotations.Nullable;

public class ConduitBlockEntity
extends BlockEntity {
    private static final int BLOCK_REFRESH_RATE = 2;
    private static final int EFFECT_DURATION = 13;
    private static final float ROTATION_SPEED = -0.0375f;
    private static final int MIN_ACTIVE_SIZE = 16;
    public static final int MIN_KILL_SIZE = 42;
    private static final int KILL_RANGE = 8;
    private static final Block[] VALID_BLOCKS = new Block[]{Blocks.PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.SEA_LANTERN, Blocks.DARK_PRISMARINE};
    public int tickCount;
    private float activeRotation;
    private boolean isActive;
    private boolean isHunting;
    public final List<BlockPos> effectBlocks = Lists.newArrayList();
    public @Nullable EntityReference<LivingEntity> destroyTarget;
    private long nextAmbientSoundActivation;
    private static transient /* synthetic */ String imrDWnxstD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ConduitBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.CONDUIT, pos, blockState);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.destroyTarget = EntityReference.read(input, "Target");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        EntityReference.store(this.destroyTarget, output, "Target");
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ConduitBlockEntity blockEntity) {
        ++blockEntity.tickCount;
        long gameTime = level.getGameTime();
        List<BlockPos> list = blockEntity.effectBlocks;
        if (gameTime % 40L == 0L) {
            blockEntity.isActive = ConduitBlockEntity.updateShape(level, pos, list);
            ConduitBlockEntity.updateHunting(blockEntity, list);
        }
        LivingEntity livingEntity = EntityReference.getLivingEntity(blockEntity.destroyTarget, level);
        ConduitBlockEntity.animationTick(level, pos, list, livingEntity, blockEntity.tickCount);
        if (blockEntity.isActive()) {
            blockEntity.activeRotation += 1.0f;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ConduitBlockEntity blockEntity) {
        ++blockEntity.tickCount;
        long gameTime = level.getGameTime();
        List<BlockPos> list = blockEntity.effectBlocks;
        if (gameTime % 40L == 0L) {
            boolean flag = ConduitBlockEntity.updateShape(level, pos, list);
            if (flag != blockEntity.isActive) {
                SoundEvent soundEvent = flag ? SoundEvents.CONDUIT_ACTIVATE : SoundEvents.CONDUIT_DEACTIVATE;
                level.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            blockEntity.isActive = flag;
            ConduitBlockEntity.updateHunting(blockEntity, list);
            if (flag) {
                ConduitBlockEntity.applyEffects(level, pos, list);
                ConduitBlockEntity.updateAndAttackTarget((ServerLevel)level, pos, state, blockEntity, list.size() >= 42);
            }
        }
        if (blockEntity.isActive()) {
            if (gameTime % 80L == 0L) {
                level.playSound(null, pos, SoundEvents.CONDUIT_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            if (gameTime > blockEntity.nextAmbientSoundActivation) {
                blockEntity.nextAmbientSoundActivation = gameTime + 60L + (long)level.getRandom().nextInt(40);
                level.playSound(null, pos, SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
    }

    private static void updateHunting(ConduitBlockEntity blockEntity, List<BlockPos> positions) {
        blockEntity.setHunting(positions.size() >= 42);
    }

    private static boolean updateShape(Level level, BlockPos pos, List<BlockPos> positions) {
        int i1;
        int i;
        positions.clear();
        for (i = -1; i <= 1; ++i) {
            for (i1 = -1; i1 <= 1; ++i1) {
                for (int i2 = -1; i2 <= 1; ++i2) {
                    BlockPos blockPos = pos.offset(i, i1, i2);
                    if (level.isWaterAt(blockPos)) continue;
                    return false;
                }
            }
        }
        for (i = -2; i <= 2; ++i) {
            for (i1 = -2; i1 <= 2; ++i1) {
                for (int i2x = -2; i2x <= 2; ++i2x) {
                    int abs = Math.abs(i);
                    int abs1 = Math.abs(i1);
                    int abs2 = Math.abs(i2x);
                    if (abs <= 1 && abs1 <= 1 && abs2 <= 1 || (i != 0 || abs1 != 2 && abs2 != 2) && (i1 != 0 || abs != 2 && abs2 != 2) && (i2x != 0 || abs != 2 && abs1 != 2)) continue;
                    BlockPos blockPos1 = pos.offset(i, i1, i2x);
                    BlockState blockState = level.getBlockState(blockPos1);
                    for (Block block : VALID_BLOCKS) {
                        if (!blockState.is(block)) continue;
                        positions.add(blockPos1);
                    }
                }
            }
        }
        return positions.size() >= 16;
    }

    private static void applyEffects(Level level, BlockPos pos, List<BlockPos> positions) {
        ConduitBlockEntity.applyEffects(level, pos, ConduitBlockEntity.getRange(positions));
    }

    public static int getRange(List<BlockPos> positions) {
        int size = positions.size();
        int i = size / 7 * 16;
        return i;
    }

    private static void applyEffects(Level level, BlockPos pos, int i) {
        int z;
        int y;
        int x = pos.getX();
        AABB aabb = new AABB(x, y = pos.getY(), z = pos.getZ(), x + 1, y + 1, z + 1).inflate(i).expandTowards(0.0, level.getHeight(), 0.0);
        List<Player> entitiesOfClass = level.getEntitiesOfClass(Player.class, aabb);
        if (!entitiesOfClass.isEmpty()) {
            for (Player player : entitiesOfClass) {
                if (!pos.closerThan(player.blockPosition(), i) || !player.isInWaterOrRain()) continue;
                player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, true), EntityPotionEffectEvent.Cause.CONDUIT);
            }
        }
    }

    private static void updateAndAttackTarget(ServerLevel level, BlockPos pos, BlockState state, ConduitBlockEntity blockEntity, boolean canDestroy) {
        ConduitBlockEntity.updateAndAttackTarget(level, pos, state, blockEntity, canDestroy, true);
    }

    public static void updateAndAttackTarget(ServerLevel level, BlockPos pos, BlockState state, ConduitBlockEntity blockEntity, boolean canDestroy, boolean damageTarget) {
        EntityReference<LivingEntity> entityReference = ConduitBlockEntity.updateDestroyTarget(blockEntity.destroyTarget, level, pos, canDestroy);
        LivingEntity livingEntity = EntityReference.getLivingEntity(entityReference, level);
        if (damageTarget && livingEntity != null && livingEntity.hurtServer(level, level.damageSources().magic().eventBlockDamager(level, pos), 4.0f)) {
            level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        if (!Objects.equals(entityReference, blockEntity.destroyTarget)) {
            blockEntity.destroyTarget = entityReference;
            level.sendBlockUpdated(pos, state, state, 2);
        }
    }

    public static @Nullable EntityReference<LivingEntity> updateDestroyTarget(@Nullable EntityReference<LivingEntity> destroyTarget, ServerLevel level, BlockPos pos, boolean canDestroy) {
        if (!canDestroy) {
            return null;
        }
        if (destroyTarget == null) {
            return ConduitBlockEntity.selectNewTarget(level, pos);
        }
        LivingEntity livingEntity = EntityReference.getLivingEntity(destroyTarget, level);
        return livingEntity != null && livingEntity.isAlive() && pos.closerThan(livingEntity.blockPosition(), 8.0) ? destroyTarget : null;
    }

    private static @Nullable EntityReference<LivingEntity> selectNewTarget(ServerLevel level, BlockPos pos) {
        List entitiesOfClass = level.getEntitiesOfClass(LivingEntity.class, ConduitBlockEntity.getDestroyRangeAABB(pos), livingEntity -> livingEntity instanceof Enemy && livingEntity.isInWaterOrRain());
        return entitiesOfClass.isEmpty() ? null : EntityReference.of((LivingEntity)Util.getRandom(entitiesOfClass, level.random));
    }

    public static AABB getDestroyRangeAABB(BlockPos pos) {
        return new AABB(pos).inflate(8.0);
    }

    private static void animationTick(Level level, BlockPos pos, List<BlockPos> positions, @Nullable Entity entity, int tickCount) {
        float f;
        RandomSource randomSource = level.random;
        double d = Mth.sin((float)(tickCount + 35) * 0.1f) / 2.0f + 0.5f;
        d = (d * d + d) * (double)0.3f;
        Vec3 vec3 = new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 1.5 + d, (double)pos.getZ() + 0.5);
        for (BlockPos blockPos : positions) {
            if (randomSource.nextInt(50) != 0) continue;
            BlockPos blockPos1 = blockPos.subtract(pos);
            f = -0.5f + randomSource.nextFloat() + (float)blockPos1.getX();
            float f1 = -2.0f + randomSource.nextFloat() + (float)blockPos1.getY();
            float f2 = -0.5f + randomSource.nextFloat() + (float)blockPos1.getZ();
            level.addParticle(ParticleTypes.NAUTILUS, vec3.x, vec3.y, vec3.z, f, f1, f2);
        }
        if (entity != null) {
            Vec3 vec31 = new Vec3(entity.getX(), entity.getEyeY(), entity.getZ());
            float f3 = (-0.5f + randomSource.nextFloat()) * (3.0f + entity.getBbWidth());
            float f4 = -1.0f + randomSource.nextFloat() * entity.getBbHeight();
            f = (-0.5f + randomSource.nextFloat()) * (3.0f + entity.getBbWidth());
            Vec3 vec32 = new Vec3(f3, f4, f);
            level.addParticle(ParticleTypes.NAUTILUS, vec31.x, vec31.y, vec31.z, vec32.x, vec32.y, vec32.z);
        }
    }

    public boolean isActive() {
        return this.isActive;
    }

    public boolean isHunting() {
        return this.isHunting;
    }

    private void setHunting(boolean isHunting) {
        this.isHunting = isHunting;
    }

    public float getActiveRotation(float partialTick) {
        return (this.activeRotation + partialTick) * -0.0375f;
    }
}

