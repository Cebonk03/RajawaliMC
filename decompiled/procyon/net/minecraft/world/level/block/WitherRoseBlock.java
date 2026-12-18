// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class WitherRoseBlock extends FlowerBlock
{
    public static final MapCodec<WitherRoseBlock> CODEC;
    
    @Override
    public MapCodec<WitherRoseBlock> codec() {
        return WitherRoseBlock.CODEC;
    }
    
    public WitherRoseBlock(final Holder<MobEffect> effect, final float seconds, final Properties properties) {
        this(FlowerBlock.makeEffectList(effect, seconds), properties);
    }
    
    public WitherRoseBlock(final SuspiciousStewEffects suspiciousStewEffects, final Properties properties) {
        super(suspiciousStewEffects, properties);
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || state.is(Blocks.NETHERRACK) || state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final VoxelShape shape = this.getShape(state, level, pos, CollisionContext.empty());
        final Vec3 center = shape.bounds().getCenter();
        final double d = pos.getX() + center.x;
        final double d2 = pos.getZ() + center.z;
        for (int i = 0; i < 3; ++i) {
            if (random.nextBoolean()) {
                level.addParticle(ParticleTypes.SMOKE, d + random.nextDouble() / 5.0, pos.getY() + (0.5 - random.nextDouble()), d2 + random.nextDouble() / 5.0, 0.0, 0.0, 0.0);
            }
        }
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (level instanceof final ServerLevel serverLevel) {
            if (level.getDifficulty() != Difficulty.PEACEFUL && entity instanceof LivingEntity) {
                final LivingEntity livingEntity = (LivingEntity)entity;
                if (!livingEntity.isInvulnerableTo(serverLevel, level.damageSources().wither())) {
                    livingEntity.addEffect(this.getBeeInteractionEffect(), EntityPotionEffectEvent.Cause.WITHER_ROSE);
                }
            }
        }
    }
    
    @Override
    public MobEffectInstance getBeeInteractionEffect() {
        return new MobEffectInstance(MobEffects.WITHER, 40);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(FlowerBlock.EFFECTS_FIELD.forGetter(FlowerBlock::getSuspiciousEffects), BlockBehaviour.propertiesCodec()).apply(instance, WitherRoseBlock::new));
    }
}
