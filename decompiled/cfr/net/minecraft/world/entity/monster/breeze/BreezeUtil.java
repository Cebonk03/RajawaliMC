/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.monster.breeze;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BreezeUtil {
    private static final double MAX_LINE_OF_SIGHT_TEST_RANGE = 50.0;
    private static transient /* synthetic */ String AGHnkNzWYR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Vec3 randomPointBehindTarget(LivingEntity target, RandomSource random) {
        int i = 90;
        float f = target.yHeadRot + 180.0f + (float)random.nextGaussian() * 90.0f / 2.0f;
        float f1 = Mth.lerp(random.nextFloat(), 4.0f, 8.0f);
        Vec3 vec3 = Vec3.directionFromRotation(0.0f, f).scale(f1);
        return target.position().add(vec3);
    }

    public static boolean hasLineOfSight(Breeze breeze, Vec3 pos) {
        Vec3 vec3 = new Vec3(breeze.getX(), breeze.getY(), breeze.getZ());
        return !(pos.distanceTo(vec3) > BreezeUtil.getMaxLineOfSightTestRange(breeze)) && breeze.level().clip(new ClipContext(vec3, pos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, breeze)).getType() == HitResult.Type.MISS;
    }

    private static double getMaxLineOfSightTestRange(Breeze breeze) {
        return Math.max(50.0, breeze.getAttributeValue(Attributes.FOLLOW_RANGE));
    }
}

