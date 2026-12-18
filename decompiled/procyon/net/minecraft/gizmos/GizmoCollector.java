// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

public interface GizmoCollector
{
    public static final GizmoProperties IGNORED = new GizmoProperties() {
        @Override
        public GizmoProperties setAlwaysOnTop() {
            return this;
        }
        
        @Override
        public GizmoProperties persistForMillis(final int time) {
            return this;
        }
        
        @Override
        public GizmoProperties fadeOut() {
            return this;
        }
    };
    public static final GizmoCollector NOOP = gizmo -> GizmoCollector.IGNORED;
    
    GizmoProperties add(final Gizmo p0);
}
