// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class WitherWallSkullBlock extends WallSkullBlock
{
    public static final MapCodec<WitherWallSkullBlock> CODEC;
    
    @Override
    public MapCodec<WitherWallSkullBlock> codec() {
        return WitherWallSkullBlock.CODEC;
    }
    
    protected WitherWallSkullBlock(final Properties properties) {
        super(SkullBlock.Types.WITHER_SKELETON, properties);
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        WitherSkullBlock.checkSpawn(level, pos);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WitherWallSkullBlock::new);
    }
}
