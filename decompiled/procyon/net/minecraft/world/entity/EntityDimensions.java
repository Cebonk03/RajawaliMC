// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

record EntityDimensions(float width, float height, float eyeHeight, EntityAttachments attachments, boolean fixed) {
    private EntityDimensions(final float width, final float height, final boolean fixed) {
        this(width, height, defaultEyeHeight(height), EntityAttachments.createDefault(width, height), fixed);
    }
    
    private static float defaultEyeHeight(final float height) {
        return height * 0.85f;
    }
    
    public AABB makeBoundingBox(final Vec3 pos) {
        return this.makeBoundingBox(pos.x, pos.y, pos.z);
    }
    
    public AABB makeBoundingBox(final double x, final double y, final double z) {
        final float f = this.width / 2.0f;
        final float f2 = this.height;
        return new AABB(x - f, y, z - f, x + f, y + f2, z + f);
    }
    
    public EntityDimensions scale(final float factor) {
        return this.scale(factor, factor);
    }
    
    public EntityDimensions scale(final float widthFactor, final float heightFactor) {
        return (!this.fixed && (widthFactor != 1.0f || heightFactor != 1.0f)) ? new EntityDimensions(this.width * widthFactor, this.height * heightFactor, this.eyeHeight * heightFactor, this.attachments.scale(widthFactor, heightFactor, widthFactor), false) : this;
    }
    
    public static EntityDimensions scalable(final float width, final float height) {
        return new EntityDimensions(width, height, false);
    }
    
    public static EntityDimensions fixed(final float width, final float height) {
        return new EntityDimensions(width, height, true);
    }
    
    public EntityDimensions withEyeHeight(final float eyeHeight) {
        return new EntityDimensions(this.width, this.height, eyeHeight, this.attachments, this.fixed);
    }
    
    public EntityDimensions withAttachments(final EntityAttachments.Builder attachments) {
        return new EntityDimensions(this.width, this.height, this.eyeHeight, attachments.build(this.width, this.height), this.fixed);
    }
}
