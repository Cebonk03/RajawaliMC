// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class PlayerWallHeadBlock extends WallSkullBlock
{
    public static final MapCodec<PlayerWallHeadBlock> CODEC;
    
    @Override
    public MapCodec<PlayerWallHeadBlock> codec() {
        return PlayerWallHeadBlock.CODEC;
    }
    
    protected PlayerWallHeadBlock(final Properties properties) {
        super(SkullBlock.Types.PLAYER, properties);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PlayerWallHeadBlock::new);
    }
}
