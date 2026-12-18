/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gizmos;

import net.minecraft.core.Direction;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.Vec3;

public record RectGizmo(Vec3 a, Vec3 b, Vec3 c, Vec3 d, GizmoStyle style) implements Gizmo
{
    private static transient /* synthetic */ String yKChnuqkTy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static RectGizmo fromCuboidFace(Vec3 pos1, Vec3 pos2, Direction face, GizmoStyle style) {
        return switch (face) {
            default -> throw new MatchException(null, null);
            case Direction.DOWN -> new RectGizmo(new Vec3(pos1.x, pos1.y, pos1.z), new Vec3(pos2.x, pos1.y, pos1.z), new Vec3(pos2.x, pos1.y, pos2.z), new Vec3(pos1.x, pos1.y, pos2.z), style);
            case Direction.UP -> new RectGizmo(new Vec3(pos1.x, pos2.y, pos1.z), new Vec3(pos1.x, pos2.y, pos2.z), new Vec3(pos2.x, pos2.y, pos2.z), new Vec3(pos2.x, pos2.y, pos1.z), style);
            case Direction.NORTH -> new RectGizmo(new Vec3(pos1.x, pos1.y, pos1.z), new Vec3(pos1.x, pos2.y, pos1.z), new Vec3(pos2.x, pos2.y, pos1.z), new Vec3(pos2.x, pos1.y, pos1.z), style);
            case Direction.SOUTH -> new RectGizmo(new Vec3(pos1.x, pos1.y, pos2.z), new Vec3(pos2.x, pos1.y, pos2.z), new Vec3(pos2.x, pos2.y, pos2.z), new Vec3(pos1.x, pos2.y, pos2.z), style);
            case Direction.WEST -> new RectGizmo(new Vec3(pos1.x, pos1.y, pos1.z), new Vec3(pos1.x, pos1.y, pos2.z), new Vec3(pos1.x, pos2.y, pos2.z), new Vec3(pos1.x, pos2.y, pos1.z), style);
            case Direction.EAST -> new RectGizmo(new Vec3(pos2.x, pos1.y, pos1.z), new Vec3(pos2.x, pos2.y, pos1.z), new Vec3(pos2.x, pos2.y, pos2.z), new Vec3(pos2.x, pos1.y, pos2.z), style);
        };
    }

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        int i;
        if (this.style.hasFill()) {
            i = this.style.multipliedFill(alphaMultiplier);
            primitives.addQuad(this.a, this.b, this.c, this.d, i);
        }
        if (this.style.hasStroke()) {
            i = this.style.multipliedStroke(alphaMultiplier);
            primitives.addLine(this.a, this.b, i, this.style.strokeWidth());
            primitives.addLine(this.b, this.c, i, this.style.strokeWidth());
            primitives.addLine(this.c, this.d, i, this.style.strokeWidth());
            primitives.addLine(this.d, this.a, i, this.style.strokeWidth());
        }
    }
}

