// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.phys.Vec3;
import java.util.List;

public enum EntityAttachment
{
    PASSENGER(Fallback.AT_HEIGHT), 
    VEHICLE(Fallback.AT_FEET), 
    NAME_TAG(Fallback.AT_HEIGHT), 
    WARDEN_CHEST(Fallback.AT_CENTER);
    
    public static final EntityAttachment[] VALUES;
    private final Fallback fallback;
    
    private EntityAttachment(final Fallback fallback) {
        this.fallback = fallback;
    }
    
    public List<Vec3> createFallbackPoints(final float width, final float height) {
        return this.fallback.create(width, height);
    }
    
    static {
        VALUES = values();
    }
    
    public interface Fallback
    {
        public static final List<Vec3> ZERO = List.of(Vec3.ZERO);
        public static final Fallback AT_FEET = (width, height) -> Fallback.ZERO;
        public static final Fallback AT_HEIGHT = (width, height) -> List.of(new Vec3(0.0, height, 0.0));
        public static final Fallback AT_CENTER = (width, height) -> List.of(new Vec3(0.0, height / 2.0, 0.0));
        
        List<Vec3> create(final float p0, final float p1);
    }
}
