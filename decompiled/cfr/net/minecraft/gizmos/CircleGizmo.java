/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gizmos;

import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.Vec3;

public record CircleGizmo(Vec3 pos, float radius, GizmoStyle style) implements Gizmo
{
    private static final int CIRCLE_VERTICES = 20;
    private static final float SEGMENT_SIZE_RADIANS = 0.31415927f;
    private static transient /* synthetic */ String KYGtMNbbGX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        if (this.style.hasStroke() || this.style.hasFill()) {
            int i;
            Vec3[] vec3s = new Vec3[21];
            for (i = 0; i < 20; ++i) {
                Vec3 vec3;
                float f = (float)i * 0.31415927f;
                vec3s[i] = vec3 = this.pos.add((float)((double)this.radius * Math.cos(f)), 0.0, (float)((double)this.radius * Math.sin(f)));
            }
            vec3s[20] = vec3s[0];
            if (this.style.hasFill()) {
                i = this.style.multipliedFill(alphaMultiplier);
                primitives.addTriangleFan(vec3s, i);
            }
            if (this.style.hasStroke()) {
                i = this.style.multipliedStroke(alphaMultiplier);
                for (int i1 = 0; i1 < 20; ++i1) {
                    primitives.addLine(vec3s[i1], vec3s[i1 + 1], i, this.style.strokeWidth());
                }
            }
        }
    }
}

