// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;

record CuboidGizmo(AABB aabb, GizmoStyle style, boolean coloredCornerStroke) implements Gizmo {
    @Override
    public void emit(final GizmoPrimitives primitives, final float alphaMultiplier) {
        final double d = this.aabb.minX;
        final double d2 = this.aabb.minY;
        final double d3 = this.aabb.minZ;
        final double d4 = this.aabb.maxX;
        final double d5 = this.aabb.maxY;
        final double d6 = this.aabb.maxZ;
        if (this.style.hasFill()) {
            final int i = this.style.multipliedFill(alphaMultiplier);
            primitives.addQuad(new Vec3(d4, d2, d3), new Vec3(d4, d5, d3), new Vec3(d4, d5, d6), new Vec3(d4, d2, d6), i);
            primitives.addQuad(new Vec3(d, d2, d3), new Vec3(d, d2, d6), new Vec3(d, d5, d6), new Vec3(d, d5, d3), i);
            primitives.addQuad(new Vec3(d, d2, d3), new Vec3(d, d5, d3), new Vec3(d4, d5, d3), new Vec3(d4, d2, d3), i);
            primitives.addQuad(new Vec3(d, d2, d6), new Vec3(d4, d2, d6), new Vec3(d4, d5, d6), new Vec3(d, d5, d6), i);
            primitives.addQuad(new Vec3(d, d5, d3), new Vec3(d, d5, d6), new Vec3(d4, d5, d6), new Vec3(d4, d5, d3), i);
            primitives.addQuad(new Vec3(d, d2, d3), new Vec3(d4, d2, d3), new Vec3(d4, d2, d6), new Vec3(d, d2, d6), i);
        }
        if (this.style.hasStroke()) {
            final int i = this.style.multipliedStroke(alphaMultiplier);
            primitives.addLine(new Vec3(d, d2, d3), new Vec3(d4, d2, d3), this.coloredCornerStroke ? ARGB.multiply(i, -34953) : i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d, d2, d3), new Vec3(d, d5, d3), this.coloredCornerStroke ? ARGB.multiply(i, -8913033) : i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d, d2, d3), new Vec3(d, d2, d6), this.coloredCornerStroke ? ARGB.multiply(i, -8947713) : i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d4, d2, d3), new Vec3(d4, d5, d3), i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d4, d5, d3), new Vec3(d, d5, d3), i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d, d5, d3), new Vec3(d, d5, d6), i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d, d5, d6), new Vec3(d, d2, d6), i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d, d2, d6), new Vec3(d4, d2, d6), i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d4, d2, d6), new Vec3(d4, d2, d3), i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d, d5, d6), new Vec3(d4, d5, d6), i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d4, d2, d6), new Vec3(d4, d5, d6), i, this.style.strokeWidth());
            primitives.addLine(new Vec3(d4, d5, d3), new Vec3(d4, d5, d6), i, this.style.strokeWidth());
        }
    }
}
