// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import java.util.Map;
import com.mojang.serialization.MapCodec;

public class PiglinWallSkullBlock extends WallSkullBlock
{
    public static final MapCodec<PiglinWallSkullBlock> CODEC;
    private static final Map<Direction, VoxelShape> SHAPES;
    
    @Override
    public MapCodec<PiglinWallSkullBlock> codec() {
        return PiglinWallSkullBlock.CODEC;
    }
    
    public PiglinWallSkullBlock(final Properties properties) {
        super(SkullBlock.Types.PIGLIN, properties);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return PiglinWallSkullBlock.SHAPES.get(state.getValue(WallSkullBlock.FACING));
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PiglinWallSkullBlock::new);
        SHAPES = Shapes.rotateHorizontal(Block.boxZ(10.0, 8.0, 8.0, 16.0));
    }
}
