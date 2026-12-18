// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

public class Ease
{
    public static float inBack(final float progress) {
        final float f = 1.70158f;
        final float f2 = 2.70158f;
        return Mth.square(progress) * (2.70158f * progress - 1.70158f);
    }
    
    public static float inBounce(final float progress) {
        return 1.0f - outBounce(1.0f - progress);
    }
    
    public static float inCubic(final float progress) {
        return Mth.cube(progress);
    }
    
    public static float inElastic(final float progress) {
        if (progress == 0.0f) {
            return 0.0f;
        }
        if (progress == 1.0f) {
            return 1.0f;
        }
        final float f = 2.0943952f;
        return (float)(-Math.pow(2.0, 10.0 * progress - 10.0) * Math.sin((progress * 10.0 - 10.75) * 2.094395160675049));
    }
    
    public static float inExpo(final float progress) {
        return (progress == 0.0f) ? 0.0f : ((float)Math.pow(2.0, 10.0 * progress - 10.0));
    }
    
    public static float inQuart(final float progress) {
        return Mth.square(Mth.square(progress));
    }
    
    public static float inQuint(final float progress) {
        return Mth.square(Mth.square(progress)) * progress;
    }
    
    public static float inSine(final float progress) {
        return 1.0f - Mth.cos(progress * 1.5707964f);
    }
    
    public static float inOutBounce(final float progress) {
        return (progress < 0.5f) ? ((1.0f - outBounce(1.0f - 2.0f * progress)) / 2.0f) : ((1.0f + outBounce(2.0f * progress - 1.0f)) / 2.0f);
    }
    
    public static float inOutCirc(final float progress) {
        return (progress < 0.5f) ? ((float)((1.0 - Math.sqrt(1.0 - Math.pow(2.0 * progress, 2.0))) / 2.0)) : ((float)((Math.sqrt(1.0 - Math.pow(-2.0 * progress + 2.0, 2.0)) + 1.0) / 2.0));
    }
    
    public static float inOutCubic(final float progress) {
        return (progress < 0.5f) ? (4.0f * Mth.cube(progress)) : ((float)(1.0 - Math.pow(-2.0 * progress + 2.0, 3.0) / 2.0));
    }
    
    public static float inOutQuad(final float progress) {
        return (progress < 0.5f) ? (2.0f * Mth.square(progress)) : ((float)(1.0 - Math.pow(-2.0 * progress + 2.0, 2.0) / 2.0));
    }
    
    public static float inOutQuart(final float progress) {
        return (progress < 0.5f) ? (8.0f * Mth.square(Mth.square(progress))) : ((float)(1.0 - Math.pow(-2.0 * progress + 2.0, 4.0) / 2.0));
    }
    
    public static float inOutQuint(final float progress) {
        return (progress < 0.5) ? (16.0f * progress * progress * progress * progress * progress) : ((float)(1.0 - Math.pow(-2.0 * progress + 2.0, 5.0) / 2.0));
    }
    
    public static float outBounce(final float progress) {
        final float f = 7.5625f;
        final float f2 = 2.75f;
        if (progress < 0.36363637f) {
            return 7.5625f * Mth.square(progress);
        }
        if (progress < 0.72727275f) {
            return 7.5625f * Mth.square(progress - 0.54545456f) + 0.75f;
        }
        return (progress < 0.9090909090909091) ? (7.5625f * Mth.square(progress - 0.8181818f) + 0.9375f) : (7.5625f * Mth.square(progress - 0.95454544f) + 0.984375f);
    }
    
    public static float outElastic(final float progress) {
        final float f = 2.0943952f;
        if (progress == 0.0f) {
            return 0.0f;
        }
        return (progress == 1.0f) ? 1.0f : ((float)(Math.pow(2.0, -10.0 * progress) * Math.sin((progress * 10.0 - 0.75) * 2.094395160675049) + 1.0));
    }
    
    public static float outExpo(final float progress) {
        return (progress == 1.0f) ? 1.0f : (1.0f - (float)Math.pow(2.0, -10.0 * progress));
    }
    
    public static float outQuad(final float progress) {
        return 1.0f - Mth.square(1.0f - progress);
    }
    
    public static float outQuint(final float progress) {
        return 1.0f - (float)Math.pow(1.0 - progress, 5.0);
    }
    
    public static float outSine(final float progress) {
        return Mth.sin(progress * 1.5707964f);
    }
    
    public static float inOutSine(final float progress) {
        return -(Mth.cos(3.1415927f * progress) - 1.0f) / 2.0f;
    }
    
    public static float outBack(final float progress) {
        final float f = 1.70158f;
        final float f2 = 2.70158f;
        return 1.0f + 2.70158f * Mth.cube(progress - 1.0f) + 1.70158f * Mth.square(progress - 1.0f);
    }
    
    public static float outQuart(final float progress) {
        return 1.0f - Mth.square(Mth.square(1.0f - progress));
    }
    
    public static float outCubic(final float progress) {
        return 1.0f - Mth.cube(1.0f - progress);
    }
    
    public static float inOutExpo(final float progress) {
        if (progress < 0.5f) {
            return (progress == 0.0f) ? 0.0f : ((float)(Math.pow(2.0, 20.0 * progress - 10.0) / 2.0));
        }
        return (progress == 1.0f) ? 1.0f : ((float)((2.0 - Math.pow(2.0, -20.0 * progress + 10.0)) / 2.0));
    }
    
    public static float inQuad(final float progress) {
        return progress * progress;
    }
    
    public static float outCirc(final float progress) {
        return (float)Math.sqrt(1.0f - Mth.square(progress - 1.0f));
    }
    
    public static float inOutElastic(final float progress) {
        final float f = 1.3962635f;
        if (progress == 0.0f) {
            return 0.0f;
        }
        if (progress == 1.0f) {
            return 1.0f;
        }
        final double sin = Math.sin((20.0 * progress - 11.125) * 3.1415927410125732 * 4.0 / 9.0);
        return (progress < 0.5f) ? ((float)(-(Math.pow(2.0, 20.0 * progress - 10.0) * sin) / 2.0)) : ((float)(Math.pow(2.0, -20.0 * progress + 10.0) * sin / 2.0 + 1.0));
    }
    
    public static float inCirc(final float progress) {
        return (float)(-Math.sqrt(1.0f - progress * progress)) + 1.0f;
    }
    
    public static float inOutBack(final float progress) {
        final float f = 1.70158f;
        final float f2 = 2.5949094f;
        if (progress < 0.5f) {
            return 4.0f * progress * progress * (7.189819f * progress - 2.5949094f) / 2.0f;
        }
        final float f3 = 2.0f * progress - 2.0f;
        return (f3 * f3 * (3.5949094f * f3 + 2.5949094f) + 2.0f) / 2.0f;
    }
}
