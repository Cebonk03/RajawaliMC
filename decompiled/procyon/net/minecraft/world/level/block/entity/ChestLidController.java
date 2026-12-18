// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.util.Mth;

public class ChestLidController
{
    private boolean shouldBeOpen;
    private float openness;
    private float oOpenness;
    
    public void tickLid() {
        this.oOpenness = this.openness;
        final float f = 0.1f;
        if (!this.shouldBeOpen && this.openness > 0.0f) {
            this.openness = Math.max(this.openness - 0.1f, 0.0f);
        }
        else if (this.shouldBeOpen && this.openness < 1.0f) {
            this.openness = Math.min(this.openness + 0.1f, 1.0f);
        }
    }
    
    public float getOpenness(final float partialTick) {
        return Mth.lerp(partialTick, this.oOpenness, this.openness);
    }
    
    public void shouldBeOpen(final boolean shouldBeOpen) {
        this.shouldBeOpen = shouldBeOpen;
    }
}
