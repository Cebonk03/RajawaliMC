// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gizmos;

import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;

public class SimpleGizmoCollector implements GizmoCollector
{
    private final List<GizmoInstance> gizmos;
    private final List<GizmoInstance> temporaryGizmos;
    
    public SimpleGizmoCollector() {
        this.gizmos = new ArrayList<GizmoInstance>();
        this.temporaryGizmos = new ArrayList<GizmoInstance>();
    }
    
    @Override
    public GizmoProperties add(final Gizmo gizmo) {
        final GizmoInstance gizmoInstance = new GizmoInstance(gizmo);
        this.gizmos.add(gizmoInstance);
        return gizmoInstance;
    }
    
    public List<GizmoInstance> drainGizmos() {
        final ArrayList<GizmoInstance> list = new ArrayList<GizmoInstance>(this.gizmos);
        list.addAll(this.temporaryGizmos);
        final long millis = Util.getMillis();
        this.gizmos.removeIf(gizmoInstance -> gizmoInstance.getExpireTimeMillis() < millis);
        this.temporaryGizmos.clear();
        return list;
    }
    
    public List<GizmoInstance> getGizmos() {
        return this.gizmos;
    }
    
    public void addTemporaryGizmos(final Collection<GizmoInstance> gizmos) {
        this.temporaryGizmos.addAll(gizmos);
    }
    
    public static class GizmoInstance implements GizmoProperties
    {
        private final Gizmo gizmo;
        private boolean isAlwaysOnTop;
        private long startTimeMillis;
        private long expireTimeMillis;
        private boolean shouldFadeOut;
        
        GizmoInstance(final Gizmo gizmo) {
            this.gizmo = gizmo;
        }
        
        @Override
        public GizmoProperties setAlwaysOnTop() {
            this.isAlwaysOnTop = true;
            return this;
        }
        
        @Override
        public GizmoProperties persistForMillis(final int time) {
            this.startTimeMillis = Util.getMillis();
            this.expireTimeMillis = this.startTimeMillis + time;
            return this;
        }
        
        @Override
        public GizmoProperties fadeOut() {
            this.shouldFadeOut = true;
            return this;
        }
        
        public float getAlphaMultiplier(final long timeMillis) {
            if (this.shouldFadeOut) {
                final long l = this.expireTimeMillis - this.startTimeMillis;
                final long l2 = timeMillis - this.startTimeMillis;
                return 1.0f - Mth.clamp(l2 / (float)l, 0.0f, 1.0f);
            }
            return 1.0f;
        }
        
        public boolean isAlwaysOnTop() {
            return this.isAlwaysOnTop;
        }
        
        public long getExpireTimeMillis() {
            return this.expireTimeMillis;
        }
        
        public Gizmo gizmo() {
            return this.gizmo;
        }
    }
}
