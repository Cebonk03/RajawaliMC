// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

import net.minecraft.util.Mth;
import org.joml.Vector3fc;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

record ArrowGizmo(Vec3 start, Vec3 end, int color, float width) implements Gizmo {
    public static final float DEFAULT_WIDTH = 2.5f;
    
    @Override
    public void emit(final GizmoPrimitives primitives, final float alphaMultiplier) {
        final int i = ARGB.multiplyAlpha(this.color, alphaMultiplier);
        primitives.addLine(this.start, this.end, i, this.width);
        final Quaternionf quaternionf = new Quaternionf().rotationTo(new Vector3f(1.0f, 0.0f, 0.0f), this.end.subtract(this.start).toVector3f().normalize());
        final float f = (float)Mth.clamp(this.end.distanceTo(this.start) * 0.10000000149011612, 0.10000000149011612, 1.0);
        final Vector3f[] array;
        final Vector3f[] vector3fs = array = new Vector3f[] { quaternionf.transform(-f, f, 0.0f, new Vector3f()), quaternionf.transform(-f, 0.0f, f, new Vector3f()), quaternionf.transform(-f, -f, 0.0f, new Vector3f()), quaternionf.transform(-f, 0.0f, -f, new Vector3f()) };
        for (final Vector3f vector3f : array) {
            primitives.addLine(this.end.add(vector3f.x, vector3f.y, vector3f.z), this.end, i, this.width);
        }
    }
}
