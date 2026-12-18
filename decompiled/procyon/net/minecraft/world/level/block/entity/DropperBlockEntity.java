// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class DropperBlockEntity extends DispenserBlockEntity
{
    private static final Component DEFAULT_NAME;
    
    public DropperBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.DROPPER, pos, blockState);
    }
    
    @Override
    protected Component getDefaultName() {
        return DropperBlockEntity.DEFAULT_NAME;
    }
    
    static {
        DEFAULT_NAME = Component.translatable("container.dropper");
    }
}
