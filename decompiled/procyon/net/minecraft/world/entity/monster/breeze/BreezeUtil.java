// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.breeze;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

public class BreezeUtil
{
    private static final double MAX_LINE_OF_SIGHT_TEST_RANGE = 50.0;
    
    public static Vec3 randomPointBehindTarget(final LivingEntity target, final RandomSource random) {
        final int i = 90;
        final float f = target.yHeadRot + 180.0f + (float)random.nextGaussian() * 90.0f / 2.0f;
        final float f2 = Mth.lerp(random.nextFloat(), 4.0f, 8.0f);
        final Vec3 vec3 = Vec3.directionFromRotation(0.0f, f).scale(f2);
        return target.position().add(vec3);
    }
    
    public static boolean hasLineOfSight(final Breeze breeze, final Vec3 pos) {
        final Vec3 vec3 = new Vec3(breeze.getX(), breeze.getY(), breeze.getZ());
        return pos.distanceTo(vec3) <= getMaxLineOfSightTestRange(breeze) && breeze.level().clip(new ClipContext(vec3, pos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, breeze)).getType() == HitResult.Type.MISS;
    }
    
    private static double getMaxLineOfSightTestRange(final Breeze breeze) {
        return Math.max(50.0, breeze.getAttributeValue(Attributes.FOLLOW_RANGE));
    }
}
