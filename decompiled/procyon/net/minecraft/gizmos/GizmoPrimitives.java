// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

import net.minecraft.world.phys.Vec3;

public interface GizmoPrimitives
{
    void addPoint(final Vec3 p0, final int p1, final float p2);
    
    void addLine(final Vec3 p0, final Vec3 p1, final int p2, final float p3);
    
    void addTriangleFan(final Vec3[] p0, final int p1);
    
    void addQuad(final Vec3 p0, final Vec3 p1, final Vec3 p2, final Vec3 p3, final int p4);
    
    void addText(final Vec3 p0, final String p1, final TextGizmo.Style p2);
}
