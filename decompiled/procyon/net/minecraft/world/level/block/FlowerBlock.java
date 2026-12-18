// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import com.mojang.serialization.MapCodec;

public class FlowerBlock extends VegetationBlock implements SuspiciousEffectHolder
{
    protected static final MapCodec<SuspiciousStewEffects> EFFECTS_FIELD;
    public static final MapCodec<FlowerBlock> CODEC;
    private static final VoxelShape SHAPE;
    private final SuspiciousStewEffects suspiciousStewEffects;
    
    public MapCodec<? extends FlowerBlock> codec() {
        return FlowerBlock.CODEC;
    }
    
    public FlowerBlock(final Holder<MobEffect> effect, final float seconds, final Properties properties) {
        this(makeEffectList(effect, seconds), properties);
    }
    
    public FlowerBlock(final SuspiciousStewEffects suspiciousStewEffects, final Properties properties) {
        super(properties);
        this.suspiciousStewEffects = suspiciousStewEffects;
    }
    
    protected static SuspiciousStewEffects makeEffectList(final Holder<MobEffect> effect, final float seconds) {
        return new SuspiciousStewEffects(List.of(new SuspiciousStewEffects.Entry(effect, Mth.floor(seconds * 20.0f))));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return FlowerBlock.SHAPE.move(state.getOffset(pos));
    }
    
    @Override
    public SuspiciousStewEffects getSuspiciousEffects() {
        return this.suspiciousStewEffects;
    }
    
    public MobEffectInstance getBeeInteractionEffect() {
        return null;
    }
    
    static {
        EFFECTS_FIELD = SuspiciousStewEffects.CODEC.fieldOf("suspicious_stew_effects");
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(FlowerBlock.EFFECTS_FIELD.forGetter(FlowerBlock::getSuspiciousEffects), BlockBehaviour.propertiesCodec()).apply(instance, FlowerBlock::new));
        SHAPE = Block.column(6.0, 0.0, 10.0);
    }
}
