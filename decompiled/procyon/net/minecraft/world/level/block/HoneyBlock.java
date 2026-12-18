// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class HoneyBlock extends HalfTransparentBlock
{
    public static final MapCodec<HoneyBlock> CODEC;
    private static final double SLIDE_STARTS_WHEN_VERTICAL_SPEED_IS_AT_LEAST = 0.13;
    private static final double MIN_FALL_SPEED_TO_BE_CONSIDERED_SLIDING = 0.08;
    private static final double THROTTLE_SLIDE_SPEED_TO = 0.05;
    private static final int SLIDE_ADVANCEMENT_CHECK_INTERVAL = 20;
    private static final VoxelShape SHAPE;
    
    public MapCodec<HoneyBlock> codec() {
        return HoneyBlock.CODEC;
    }
    
    public HoneyBlock(final Properties properties) {
        super(properties);
    }
    
    private static boolean doesEntityDoHoneyBlockSlideEffects(final Entity entity) {
        return entity instanceof LivingEntity || entity instanceof AbstractMinecart || entity instanceof PrimedTnt || entity instanceof AbstractBoat;
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return HoneyBlock.SHAPE;
    }
    
    @Override
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        entity.playSound(SoundEvents.HONEY_BLOCK_SLIDE, 1.0f, 1.0f);
        if (!level.isClientSide()) {
            level.broadcastEntityEvent(entity, (byte)54);
        }
        if (entity.causeFallDamage(fallDistance, 0.2f, level.damageSources().fall())) {
            entity.playSound(super.soundType.getFallSound(), super.soundType.getVolume() * 0.5f, super.soundType.getPitch() * 0.75f);
        }
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (this.isSlidingDown(pos, entity)) {
            this.maybeDoSlideAchievement(entity, pos);
            this.doSlideMovement(entity);
            this.maybeDoSlideEffects(level, entity);
        }
        super.entityInside(state, level, pos, entity, effectApplier, pastEdges);
    }
    
    private static double getOldDeltaY(final double deltaY) {
        return deltaY / 0.9800000190734863 + 0.08;
    }
    
    private static double getNewDeltaY(final double deltaY) {
        return (deltaY - 0.08) * 0.9800000190734863;
    }
    
    private boolean isSlidingDown(final BlockPos pos, final Entity entity) {
        if (entity.onGround()) {
            return false;
        }
        if (entity.getY() > pos.getY() + 0.9375 - 1.0E-7) {
            return false;
        }
        if (getOldDeltaY(entity.getDeltaMovement().y) >= -0.08) {
            return false;
        }
        final double abs = Math.abs(pos.getX() + 0.5 - entity.getX());
        final double abs2 = Math.abs(pos.getZ() + 0.5 - entity.getZ());
        final double d = 0.4375 + entity.getBbWidth() / 2.0f;
        return abs + 1.0E-7 > d || abs2 + 1.0E-7 > d;
    }
    
    private void maybeDoSlideAchievement(final Entity entity, final BlockPos pos) {
        if (entity instanceof ServerPlayer && entity.level().getGameTime() % 20L == 0L) {
            CriteriaTriggers.HONEY_BLOCK_SLIDE.trigger((ServerPlayer)entity, entity.level().getBlockState(pos));
        }
    }
    
    private void doSlideMovement(final Entity entity) {
        final Vec3 deltaMovement = entity.getDeltaMovement();
        if (getOldDeltaY(entity.getDeltaMovement().y) < -0.13) {
            final double d = -0.05 / getOldDeltaY(entity.getDeltaMovement().y);
            entity.setDeltaMovement(new Vec3(deltaMovement.x * d, getNewDeltaY(-0.05), deltaMovement.z * d));
        }
        else {
            entity.setDeltaMovement(new Vec3(deltaMovement.x, getNewDeltaY(-0.05), deltaMovement.z));
        }
        entity.resetFallDistance();
    }
    
    private void maybeDoSlideEffects(final Level level, final Entity entity) {
        if (doesEntityDoHoneyBlockSlideEffects(entity)) {
            if (level.random.nextInt(5) == 0) {
                entity.playSound(SoundEvents.HONEY_BLOCK_SLIDE, 1.0f, 1.0f);
            }
            if (!level.isClientSide() && level.random.nextInt(5) == 0) {
                level.broadcastEntityEvent(entity, (byte)53);
            }
        }
    }
    
    public static void showSlideParticles(final Entity entity) {
        showParticles(entity, 5);
    }
    
    public static void showJumpParticles(final Entity entity) {
        showParticles(entity, 10);
    }
    
    private static void showParticles(final Entity entity, final int particleCount) {
        if (entity.level().isClientSide()) {
            final BlockState blockState = Blocks.HONEY_BLOCK.defaultBlockState();
            for (int i = 0; i < particleCount; ++i) {
                entity.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), entity.getX(), entity.getY(), entity.getZ(), 0.0, 0.0, 0.0);
            }
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(HoneyBlock::new);
        SHAPE = Block.column(14.0, 0.0, 15.0);
    }
}
