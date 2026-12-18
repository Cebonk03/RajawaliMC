// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class StructureVoidBlock extends Block
{
    public static final MapCodec<StructureVoidBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<StructureVoidBlock> codec() {
        return StructureVoidBlock.CODEC;
    }
    
    protected StructureVoidBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return StructureVoidBlock.SHAPE;
    }
    
    @Override
    protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return 1.0f;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(StructureVoidBlock::new);
        SHAPE = Block.cube(6.0);
    }
}
