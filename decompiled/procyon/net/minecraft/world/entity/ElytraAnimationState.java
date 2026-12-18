// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;

public class ElytraAnimationState
{
    private static final float DEFAULT_X_ROT = 0.2617994f;
    private static final float DEFAULT_Z_ROT = -0.2617994f;
    private float rotX;
    private float rotY;
    private float rotZ;
    private float rotXOld;
    private float rotYOld;
    private float rotZOld;
    private final LivingEntity entity;
    
    public ElytraAnimationState(final LivingEntity entity) {
        this.entity = entity;
    }
    
    public void tick() {
        this.rotXOld = this.rotX;
        this.rotYOld = this.rotY;
        this.rotZOld = this.rotZ;
        float f2;
        float f3;
        float f4;
        if (this.entity.isFallFlying()) {
            float f = 1.0f;
            final Vec3 deltaMovement = this.entity.getDeltaMovement();
            if (deltaMovement.y < 0.0) {
                final Vec3 vec3 = deltaMovement.normalize();
                f = 1.0f - (float)Math.pow(-vec3.y, 1.5);
            }
            f2 = Mth.lerp(f, 0.2617994f, 0.34906584f);
            f3 = Mth.lerp(f, -0.2617994f, -1.5707964f);
            f4 = 0.0f;
        }
        else if (this.entity.isCrouching()) {
            f2 = 0.6981317f;
            f3 = -0.7853982f;
            f4 = 0.08726646f;
        }
        else {
            f2 = 0.2617994f;
            f3 = -0.2617994f;
            f4 = 0.0f;
        }
        this.rotX += (f2 - this.rotX) * 0.3f;
        this.rotY += (f4 - this.rotY) * 0.3f;
        this.rotZ += (f3 - this.rotZ) * 0.3f;
    }
    
    public float getRotX(final float partialTick) {
        return Mth.lerp(partialTick, this.rotXOld, this.rotX);
    }
    
    public float getRotY(final float partialTick) {
        return Mth.lerp(partialTick, this.rotYOld, this.rotY);
    }
    
    public float getRotZ(final float partialTick) {
        return Mth.lerp(partialTick, this.rotZOld, this.rotZ);
    }
}
