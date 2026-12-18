// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class TransparentBlock extends HalfTransparentBlock
{
    public static final MapCodec<TransparentBlock> CODEC;
    
    protected TransparentBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected MapCodec<? extends TransparentBlock> codec() {
        return TransparentBlock.CODEC;
    }
    
    @Override
    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }
    
    @Override
    protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return 1.0f;
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TransparentBlock::new);
    }
}
