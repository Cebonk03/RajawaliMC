// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

import net.minecraft.commands.CommandResultCallback;

record Frame(int depth, CommandResultCallback returnValueConsumer, FrameControl frameControl) {
    public void returnSuccess(final int result) {
        this.returnValueConsumer.onSuccess(result);
    }
    
    public void returnFailure() {
        this.returnValueConsumer.onFailure();
    }
    
    public void discard() {
        this.frameControl.discard();
    }
    
    @FunctionalInterface
    public interface FrameControl
    {
        void discard();
    }
}
