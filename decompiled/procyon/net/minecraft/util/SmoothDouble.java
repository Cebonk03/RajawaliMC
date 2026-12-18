// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

public class SmoothDouble
{
    private double targetValue;
    private double remainingValue;
    private double lastAmount;
    
    public double getNewDeltaValue(final double input, final double multiplier) {
        this.targetValue += input;
        double d = this.targetValue - this.remainingValue;
        final double d2 = Mth.lerp(0.5, this.lastAmount, d);
        final double d3 = Math.signum(d);
        if (d3 * d > d3 * this.lastAmount) {
            d = d2;
        }
        this.lastAmount = d2;
        this.remainingValue += d * multiplier;
        return d * multiplier;
    }
    
    public void reset() {
        this.targetValue = 0.0;
        this.remainingValue = 0.0;
        this.lastAmount = 0.0;
    }
}
