// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class PlayerHeadBlock extends SkullBlock
{
    public static final MapCodec<PlayerHeadBlock> CODEC;
    
    @Override
    public MapCodec<PlayerHeadBlock> codec() {
        return PlayerHeadBlock.CODEC;
    }
    
    protected PlayerHeadBlock(final Properties properties) {
        super(Types.PLAYER, properties);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PlayerHeadBlock::new);
    }
}
