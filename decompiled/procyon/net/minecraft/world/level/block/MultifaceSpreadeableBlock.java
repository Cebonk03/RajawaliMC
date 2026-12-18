// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;

public abstract class MultifaceSpreadeableBlock extends MultifaceBlock
{
    public MultifaceSpreadeableBlock(final Properties properties) {
        super(properties);
    }
    
    public abstract MapCodec<? extends MultifaceSpreadeableBlock> codec();
    
    public abstract MultifaceSpreader getSpreader();
}
