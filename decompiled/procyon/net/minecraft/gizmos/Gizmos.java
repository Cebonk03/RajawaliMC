// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

import net.minecraft.world.entity.Entity;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public class Gizmos
{
    static final ThreadLocal<GizmoCollector> collector;
    
    private Gizmos() {
    }
    
    public static TemporaryCollection withCollector(final GizmoCollector collector) {
        final TemporaryCollection temporaryCollection = new TemporaryCollection();
        Gizmos.collector.set(collector);
        return temporaryCollection;
    }
    
    public static GizmoProperties addGizmo(final Gizmo gizmo) {
        final GizmoCollector gizmoCollector = Gizmos.collector.get();
        if (gizmoCollector == null) {
            throw new IllegalStateException("Gizmos cannot be created here! No GizmoCollector has been registered.");
        }
        return gizmoCollector.add(gizmo);
    }
    
    public static GizmoProperties cuboid(final AABB aabb, final GizmoStyle style) {
        return cuboid(aabb, style, false);
    }
    
    public static GizmoProperties cuboid(final AABB aabb, final GizmoStyle style, final boolean coloredCornerStroke) {
        return addGizmo(new CuboidGizmo(aabb, style, coloredCornerStroke));
    }
    
    public static GizmoProperties cuboid(final BlockPos pos, final GizmoStyle style) {
        return cuboid(new AABB(pos), style);
    }
    
    public static GizmoProperties cuboid(final BlockPos pos, final float margin, final GizmoStyle style) {
        return cuboid(new AABB(pos).inflate(margin), style);
    }
    
    public static GizmoProperties circle(final Vec3 pos, final float radius, final GizmoStyle style) {
        return addGizmo(new CircleGizmo(pos, radius, style));
    }
    
    public static GizmoProperties line(final Vec3 start, final Vec3 end, final int color) {
        return addGizmo(new LineGizmo(start, end, color, 3.0f));
    }
    
    public static GizmoProperties line(final Vec3 start, final Vec3 end, final int color, final float width) {
        return addGizmo(new LineGizmo(start, end, color, width));
    }
    
    public static GizmoProperties arrow(final Vec3 start, final Vec3 end, final int color) {
        return addGizmo(new ArrowGizmo(start, end, color, 2.5f));
    }
    
    public static GizmoProperties arrow(final Vec3 start, final Vec3 end, final int color, final float width) {
        return addGizmo(new ArrowGizmo(start, end, color, width));
    }
    
    public static GizmoProperties rect(final Vec3 pos1, final Vec3 pos2, final Direction face, final GizmoStyle style) {
        return addGizmo(RectGizmo.fromCuboidFace(pos1, pos2, face, style));
    }
    
    public static GizmoProperties rect(final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d, final GizmoStyle style) {
        return addGizmo(new RectGizmo(a, b, c, d, style));
    }
    
    public static GizmoProperties point(final Vec3 pos, final int color, final float size) {
        return addGizmo(new PointGizmo(pos, color, size));
    }
    
    public static GizmoProperties billboardTextOverBlock(final String text, final BlockPos pos, final int line, final int color, final float scale) {
        final double d = 1.3;
        final double d2 = 0.2;
        final GizmoProperties gizmoProperties = billboardText(text, Vec3.atLowerCornerWithOffset(pos, 0.5, 1.3 + line * 0.2, 0.5), TextGizmo.Style.forColorAndCentered(color).withScale(scale));
        gizmoProperties.setAlwaysOnTop();
        return gizmoProperties;
    }
    
    public static GizmoProperties billboardTextOverMob(final Entity entity, final int line, final String text, final int color, final float scale) {
        final double d = 2.4;
        final double d2 = 0.25;
        final double d3 = entity.getBlockX() + 0.5;
        final double d4 = entity.getY() + 2.4 + line * 0.25;
        final double d5 = entity.getBlockZ() + 0.5;
        final float f = 0.5f;
        final GizmoProperties gizmoProperties = billboardText(text, new Vec3(d3, d4, d5), TextGizmo.Style.forColor(color).withScale(scale).withLeftAlignment(0.5f));
        gizmoProperties.setAlwaysOnTop();
        return gizmoProperties;
    }
    
    public static GizmoProperties billboardText(final String text, final Vec3 pos, final TextGizmo.Style style) {
        return addGizmo(new TextGizmo(pos, text, style));
    }
    
    static {
        collector = new ThreadLocal<GizmoCollector>();
    }
    
    public static class TemporaryCollection implements AutoCloseable
    {
        private final GizmoCollector old;
        private boolean closed;
        
        TemporaryCollection() {
            this.old = Gizmos.collector.get();
        }
        
        @Override
        public void close() {
            if (!this.closed) {
                this.closed = true;
                Gizmos.collector.set(this.old);
            }
        }
    }
}
