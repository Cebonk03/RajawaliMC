// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.bukkit.block.Block;
import io.papermc.paper.event.block.BellRevealRaiderEvent;
import org.bukkit.entity.Raider;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import javax.annotation.Nullable;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.mutable.MutableInt;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.tags.EntityTypeTags;
import java.util.Iterator;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.core.Position;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import net.minecraft.core.Direction;

public class BellBlockEntity extends BlockEntity
{
    private static final int DURATION = 50;
    private static final int GLOW_DURATION = 60;
    private static final int MIN_TICKS_BETWEEN_SEARCHES = 60;
    private static final int MAX_RESONATION_TICKS = 40;
    private static final int TICKS_BEFORE_RESONATION = 5;
    private static final int SEARCH_RADIUS = 48;
    private static final int HEAR_BELL_RADIUS = 32;
    private static final int HIGHLIGHT_RAIDERS_RADIUS = 48;
    private long lastRingTimestamp;
    public int ticks;
    public boolean shaking;
    public Direction clickDirection;
    private List<LivingEntity> nearbyEntities;
    public boolean resonating;
    public int resonationTicks;
    
    public BellBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.BELL, pos, blockState);
    }
    
    @Override
    public boolean triggerEvent(final int id, final int type) {
        if (id == 1) {
            this.updateEntities();
            this.resonationTicks = 0;
            this.clickDirection = Direction.from3DDataValue(type);
            this.ticks = 0;
            return this.shaking = true;
        }
        return super.triggerEvent(id, type);
    }
    
    private static void tick(final Level level, final BlockPos pos, final BlockState state, final BellBlockEntity blockEntity, final ResonationEndAction resonationEndAction) {
        if (blockEntity.shaking) {
            ++blockEntity.ticks;
        }
        if (blockEntity.ticks >= 50) {
            blockEntity.shaking = false;
            if (!blockEntity.resonating) {
                blockEntity.nearbyEntities.clear();
            }
            blockEntity.ticks = 0;
        }
        if (blockEntity.ticks >= 5 && blockEntity.resonationTicks == 0 && areRaidersNearby(pos, blockEntity.nearbyEntities)) {
            blockEntity.resonating = true;
            level.playSound(null, pos, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        if (blockEntity.resonating) {
            if (blockEntity.resonationTicks < 40) {
                ++blockEntity.resonationTicks;
            }
            else {
                resonationEndAction.run(level, pos, blockEntity.nearbyEntities);
                blockEntity.nearbyEntities.clear();
                blockEntity.resonating = false;
            }
        }
    }
    
    public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final BellBlockEntity blockEntity) {
        tick(level, pos, state, blockEntity, BellBlockEntity::showBellParticles);
    }
    
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final BellBlockEntity blockEntity) {
        tick(level, pos, state, blockEntity, BellBlockEntity::makeRaidersGlow);
    }
    
    public void onHit(final Direction direction) {
        final BlockPos blockPos = this.getBlockPos();
        this.clickDirection = direction;
        if (this.shaking) {
            this.ticks = 0;
        }
        else {
            this.shaking = true;
        }
        super.level.blockEvent(blockPos, this.getBlockState().getBlock(), 1, direction.get3DDataValue());
    }
    
    private void updateEntities() {
        final BlockPos blockPos = this.getBlockPos();
        if (super.level.getGameTime() > this.lastRingTimestamp + 60L || this.nearbyEntities == null) {
            this.lastRingTimestamp = super.level.getGameTime();
            final AABB aabb = new AABB(blockPos).inflate(48.0);
            this.nearbyEntities = super.level.getEntitiesOfClass(LivingEntity.class, aabb);
        }
        if (!super.level.isClientSide()) {
            for (final LivingEntity livingEntity : this.nearbyEntities) {
                if (livingEntity.isAlive() && !livingEntity.isRemoved() && blockPos.closerToCenterThan(livingEntity.position(), 32.0)) {
                    livingEntity.getBrain().setMemory(MemoryModuleType.HEARD_BELL_TIME, super.level.getGameTime());
                }
            }
        }
        this.nearbyEntities.removeIf(e -> !e.isAlive());
    }
    
    private static boolean areRaidersNearby(final BlockPos pos, final List<LivingEntity> raiders) {
        for (final LivingEntity livingEntity : raiders) {
            if (livingEntity.isAlive() && !livingEntity.isRemoved() && pos.closerToCenterThan(livingEntity.position(), 32.0) && livingEntity.getType().is(EntityTypeTags.RAIDERS)) {
                return true;
            }
        }
        return false;
    }
    
    private static void makeRaidersGlow(final Level level, final BlockPos pos, final List<LivingEntity> raiders) {
        final List<org.bukkit.entity.LivingEntity> inRangeRaiders = raiders.stream().filter(raider -> isRaiderWithinRange(pos, raider)).map(e -> (org.bukkit.entity.LivingEntity)e.getBukkitEntity()).toList();
        CraftEventFactory.handleBellResonateEvent(level, pos, inRangeRaiders).forEach(e -> glow(e, pos));
    }
    
    private static void showBellParticles(final Level level, final BlockPos pos, final List<LivingEntity> raiders) {
        final MutableInt mutableInt = new MutableInt(16700985);
        final int i = (int)raiders.stream().filter(raider -> pos.closerToCenterThan(raider.position(), 48.0)).count();
        raiders.stream().filter(raider -> isRaiderWithinRange(pos, raider)).forEach(raider -> {
            final float f = 1.0f;
            final double squareRoot = Math.sqrt((raider.getX() - pos.getX()) * (raider.getX() - pos.getX()) + (raider.getZ() - pos.getZ()) * (raider.getZ() - pos.getZ()));
            final double d = pos.getX() + 0.5f + 1.0 / squareRoot * (raider.getX() - pos.getX());
            final double d2 = pos.getZ() + 0.5f + 1.0 / squareRoot * (raider.getZ() - pos.getZ());
            for (int i2 = Mth.clamp((i - 21) / -2, 3, 15), i3 = 0; i3 < i2; ++i3) {
                final int i4 = mutableInt.addAndGet(5);
                level.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, i4), d, pos.getY() + 0.5f, d2, 0.0, 0.0, 0.0);
            }
        });
    }
    
    private static boolean isRaiderWithinRange(final BlockPos pos, final LivingEntity raider) {
        return raider.isAlive() && !raider.isRemoved() && pos.closerToCenterThan(raider.position(), 48.0) && raider.getType().is(EntityTypeTags.RAIDERS);
    }
    
    @Deprecated
    @DoNotUse
    private static void glow(final LivingEntity entity) {
        glow(entity, null);
    }
    
    private static void glow(final LivingEntity entity, @Nullable final BlockPos pos) {
        if (pos != null && !new BellRevealRaiderEvent(CraftBlock.at(entity.level(), pos), (Raider)entity.getBukkitEntity()).callEvent()) {
            return;
        }
        entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60));
    }
    
    @FunctionalInterface
    interface ResonationEndAction
    {
        void run(final Level p0, final BlockPos p1, final List<LivingEntity> p2);
    }
}
