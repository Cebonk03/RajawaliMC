// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class PotatoBlock extends CropBlock
{
    public static final MapCodec<PotatoBlock> CODEC;
    private static final VoxelShape[] SHAPES;
    
    @Override
    public MapCodec<PotatoBlock> codec() {
        return PotatoBlock.CODEC;
    }
    
    public PotatoBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected ItemLike getBaseSeedId() {
        return Items.POTATO;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return PotatoBlock.SHAPES[this.getAge(state)];
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PotatoBlock::new);
        SHAPES = Block.boxes(7, i -> Block.column(16.0, 0.0, 2 + i));
    }
}
