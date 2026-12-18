/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gizmos;

import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record ArrowGizmo(Vec3 start, Vec3 end, int color, float width) implements Gizmo
{
    public static final float DEFAULT_WIDTH = 2.5f;
    private static transient /* synthetic */ String lkmkGBUnbe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        Vector3f[] vector3fs;
        int i = ARGB.multiplyAlpha(this.color, alphaMultiplier);
        primitives.addLine(this.start, this.end, i, this.width);
        Quaternionf quaternionf = new Quaternionf().rotationTo(new Vector3f(1.0f, 0.0f, 0.0f), this.end.subtract(this.start).toVector3f().normalize());
        float f = (float)Mth.clamp(this.end.distanceTo(this.start) * (double)0.1f, (double)0.1f, 1.0);
        for (Vector3f vector3f : vector3fs = new Vector3f[]{quaternionf.transform(-f, f, 0.0f, new Vector3f()), quaternionf.transform(-f, 0.0f, f, new Vector3f()), quaternionf.transform(-f, -f, 0.0f, new Vector3f()), quaternionf.transform(-f, 0.0f, -f, new Vector3f())}) {
            primitives.addLine(this.end.add(vector3f.x, vector3f.y, vector3f.z), this.end, i, this.width);
        }
    }
}

