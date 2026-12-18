// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public abstract class DirectionalBlock extends Block
{
    public static final EnumProperty<Direction> FACING;
    
    protected DirectionalBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected abstract MapCodec<? extends DirectionalBlock> codec();
    
    static {
        FACING = BlockStateProperties.FACING;
    }
}
