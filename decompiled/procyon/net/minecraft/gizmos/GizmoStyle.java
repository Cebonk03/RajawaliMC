// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

import net.minecraft.util.ARGB;

record GizmoStyle(int stroke, float strokeWidth, int fill) {
    private static final float DEFAULT_WIDTH = 2.5f;
    
    public static GizmoStyle stroke(final int stroke) {
        return new GizmoStyle(stroke, 2.5f, 0);
    }
    
    public static GizmoStyle stroke(final int stroke, final float strokeWidth) {
        return new GizmoStyle(stroke, strokeWidth, 0);
    }
    
    public static GizmoStyle fill(final int fill) {
        return new GizmoStyle(0, 0.0f, fill);
    }
    
    public static GizmoStyle strokeAndFill(final int stroke, final float strokeWidth, final int fill) {
        return new GizmoStyle(stroke, strokeWidth, fill);
    }
    
    public boolean hasFill() {
        return this.fill != 0;
    }
    
    public boolean hasStroke() {
        return this.stroke != 0 && this.strokeWidth > 0.0f;
    }
    
    public int multipliedStroke(final float alphaMultiplier) {
        return ARGB.multiplyAlpha(this.stroke, alphaMultiplier);
    }
    
    public int multipliedFill(final float alphaMultiplier) {
        return ARGB.multiplyAlpha(this.fill, alphaMultiplier);
    }
}
