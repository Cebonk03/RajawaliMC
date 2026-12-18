// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class InfestedRotatedPillarBlock extends InfestedBlock
{
    public static final MapCodec<InfestedRotatedPillarBlock> CODEC;
    
    @Override
    public MapCodec<InfestedRotatedPillarBlock> codec() {
        return InfestedRotatedPillarBlock.CODEC;
    }
    
    public InfestedRotatedPillarBlock(final Block hostBlock, final Properties properties) {
        super(hostBlock, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return RotatedPillarBlock.rotatePillar(state, rotation);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RotatedPillarBlock.AXIS);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(RotatedPillarBlock.AXIS, context.getClickedFace().getAxis());
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("host").forGetter(InfestedBlock::getHostBlock), BlockBehaviour.propertiesCodec()).apply(instance, InfestedRotatedPillarBlock::new));
    }
}
