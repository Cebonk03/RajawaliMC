// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

public interface PlayerRideableJumping extends PlayerRideable
{
    void onPlayerJump(final int p0);
    
    boolean canJump();
    
    void handleStartJump(final int p0);
    
    void handleStopJump();
    
    default int getJumpCooldown() {
        return 0;
    }
    
    default float getPlayerJumpPendingScale(final int jumpPower) {
        return (jumpPower >= 90) ? 1.0f : (0.4f + 0.4f * jumpPower / 90.0f);
    }
}
