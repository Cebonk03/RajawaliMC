// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

public class GameTestAssertPosException extends GameTestAssertException
{
    private final BlockPos absolutePos;
    private final BlockPos relativePos;
    
    public GameTestAssertPosException(final Component message, final BlockPos absolutePos, final BlockPos relativePos, final int tick) {
        super(message, tick);
        this.absolutePos = absolutePos;
        this.relativePos = relativePos;
    }
    
    @Override
    public Component getDescription() {
        return Component.translatable("test.error.position", super.message, this.absolutePos.getX(), this.absolutePos.getY(), this.absolutePos.getZ(), this.relativePos.getX(), this.relativePos.getY(), this.relativePos.getZ(), super.tick);
    }
    
    public Component getMessageToShowAtBlock() {
        return super.message;
    }
    
    public BlockPos getRelativePos() {
        return this.relativePos;
    }
    
    public BlockPos getAbsolutePos() {
        return this.absolutePos;
    }
}
