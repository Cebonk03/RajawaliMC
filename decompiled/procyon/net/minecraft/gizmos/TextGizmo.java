// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

import java.util.OptionalDouble;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

record TextGizmo(Vec3 pos, String text, Style style) implements Gizmo {
    @Override
    public void emit(final GizmoPrimitives primitives, final float alphaMultiplier) {
        Style style;
        if (alphaMultiplier < 1.0f) {
            style = new Style(ARGB.multiplyAlpha(this.style.color, alphaMultiplier), this.style.scale, this.style.adjustLeft);
        }
        else {
            style = this.style;
        }
        primitives.addText(this.pos, this.text, style);
    }
    
    record Style(int color, float scale, OptionalDouble adjustLeft) {
        public static final float DEFAULT_SCALE = 0.32f;
        
        public static Style whiteAndCentered() {
            return new Style(-1, 0.32f, OptionalDouble.empty());
        }
        
        public static Style forColorAndCentered(final int color) {
            return new Style(color, 0.32f, OptionalDouble.empty());
        }
        
        public static Style forColor(final int color) {
            return new Style(color, 0.32f, OptionalDouble.of(0.0));
        }
        
        public Style withScale(final float scale) {
            return new Style(this.color, scale, this.adjustLeft);
        }
        
        public Style withLeftAlignment(final float adjustLeft) {
            return new Style(this.color, this.scale, OptionalDouble.of(adjustLeft));
        }
    }
}
