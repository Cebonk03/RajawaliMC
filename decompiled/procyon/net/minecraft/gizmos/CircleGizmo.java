// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

import net.minecraft.world.phys.Vec3;

record CircleGizmo(Vec3 pos, float radius, GizmoStyle style) implements Gizmo {
    private static final int CIRCLE_VERTICES = 20;
    private static final float SEGMENT_SIZE_RADIANS = 0.31415927f;
    
    @Override
    public void emit(final GizmoPrimitives primitives, final float alphaMultiplier) {
        if (this.style.hasStroke() || this.style.hasFill()) {
            final Vec3[] vec3s = new Vec3[21];
            for (int i = 0; i < 20; ++i) {
                final float f = i * 0.31415927f;
                final Vec3 vec3 = this.pos.add((float)(this.radius * Math.cos(f)), 0.0, (float)(this.radius * Math.sin(f)));
                vec3s[i] = vec3;
            }
            vec3s[20] = vec3s[0];
            if (this.style.hasFill()) {
                final int i = this.style.multipliedFill(alphaMultiplier);
                primitives.addTriangleFan(vec3s, i);
            }
            if (this.style.hasStroke()) {
                final int i = this.style.multipliedStroke(alphaMultiplier);
                for (int i2 = 0; i2 < 20; ++i2) {
                    primitives.addLine(vec3s[i2], vec3s[i2 + 1], i, this.style.strokeWidth());
                }
            }
        }
    }
}
