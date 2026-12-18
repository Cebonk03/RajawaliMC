// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import org.joml.Vector4f;
import org.joml.Vector3f;
import net.minecraft.world.phys.Vec3;

public class ARGB
{
    private static final int LINEAR_CHANNEL_DEPTH = 1024;
    private static final short[] SRGB_TO_LINEAR;
    private static final byte[] LINEAR_TO_SRGB;
    
    private static float computeSrgbToLinear(final float value) {
        return (value >= 0.04045f) ? ((float)Math.pow((value + 0.055) / 1.055, 2.4)) : (value / 12.92f);
    }
    
    private static float computeLinearToSrgb(final float value) {
        return (value >= 0.0031308f) ? ((float)(1.055 * Math.pow(value, 0.4166666666666667) - 0.055)) : (12.92f * value);
    }
    
    public static float srgbToLinearChannel(final int srgb) {
        return ARGB.SRGB_TO_LINEAR[srgb] / 1023.0f;
    }
    
    public static int linearToSrgbChannel(final float linear) {
        return ARGB.LINEAR_TO_SRGB[Mth.floor(linear * 1023.0f)] & 0xFF;
    }
    
    public static int meanLinear(final int srgb1, final int srgb2, final int srgb3, final int srgb4) {
        return color((alpha(srgb1) + alpha(srgb2) + alpha(srgb3) + alpha(srgb4)) / 4, linearChannelMean(red(srgb1), red(srgb2), red(srgb3), red(srgb4)), linearChannelMean(green(srgb1), green(srgb2), green(srgb3), green(srgb4)), linearChannelMean(blue(srgb1), blue(srgb2), blue(srgb3), blue(srgb4)));
    }
    
    private static int linearChannelMean(final int c1, final int c2, final int c3, final int c4) {
        final int i = (ARGB.SRGB_TO_LINEAR[c1] + ARGB.SRGB_TO_LINEAR[c2] + ARGB.SRGB_TO_LINEAR[c3] + ARGB.SRGB_TO_LINEAR[c4]) / 4;
        return ARGB.LINEAR_TO_SRGB[i] & 0xFF;
    }
    
    public static int alpha(final int color) {
        return color >>> 24;
    }
    
    public static int red(final int color) {
        return color >> 16 & 0xFF;
    }
    
    public static int green(final int color) {
        return color >> 8 & 0xFF;
    }
    
    public static int blue(final int color) {
        return color & 0xFF;
    }
    
    public static int color(final int alpha, final int red, final int green, final int blue) {
        return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
    }
    
    public static int color(final int red, final int green, final int blue) {
        return color(255, red, green, blue);
    }
    
    public static int color(final Vec3 color) {
        return color(as8BitChannel((float)color.x()), as8BitChannel((float)color.y()), as8BitChannel((float)color.z()));
    }
    
    public static int multiply(final int color1, final int color2) {
        if (color1 == -1) {
            return color2;
        }
        return (color2 == -1) ? color1 : color(alpha(color1) * alpha(color2) / 255, red(color1) * red(color2) / 255, green(color1) * green(color2) / 255, blue(color1) * blue(color2) / 255);
    }
    
    public static int addRgb(final int color1, final int color2) {
        return color(alpha(color1), Math.min(red(color1) + red(color2), 255), Math.min(green(color1) + green(color2), 255), Math.min(blue(color1) + blue(color2), 255));
    }
    
    public static int subtractRgb(final int color1, final int color2) {
        return color(alpha(color1), Math.max(red(color1) - red(color2), 0), Math.max(green(color1) - green(color2), 0), Math.max(blue(color1) - blue(color2), 0));
    }
    
    public static int multiplyAlpha(final int color, final float alphaMultiplier) {
        if (color == 0 || alphaMultiplier <= 0.0f) {
            return 0;
        }
        return (alphaMultiplier >= 1.0f) ? color : color(alphaFloat(color) * alphaMultiplier, color);
    }
    
    public static int scaleRGB(final int color, final float scale) {
        return scaleRGB(color, scale, scale, scale);
    }
    
    public static int scaleRGB(final int color, final float redScale, final float greenScale, final float blueScale) {
        return color(alpha(color), Math.clamp((int)(red(color) * redScale), 0, 255), Math.clamp((int)(green(color) * greenScale), 0, 255), Math.clamp((int)(blue(color) * blueScale), 0, 255));
    }
    
    public static int scaleRGB(final int color, final int scale) {
        return color(alpha(color), Math.clamp(red(color) * (long)scale / 255L, 0, 255), Math.clamp(green(color) * (long)scale / 255L, 0, 255), Math.clamp(blue(color) * (long)scale / 255L, 0, 255));
    }
    
    public static int greyscale(final int color) {
        final int i = (int)(red(color) * 0.3f + green(color) * 0.59f + blue(color) * 0.11f);
        return color(alpha(color), i, i, i);
    }
    
    public static int alphaBlend(final int destination, final int source) {
        final int i = alpha(destination);
        final int i2 = alpha(source);
        if (i2 == 255) {
            return source;
        }
        if (i2 == 0) {
            return destination;
        }
        final int i3 = i2 + i * (255 - i2) / 255;
        return color(i3, alphaBlendChannel(i3, i2, red(destination), red(source)), alphaBlendChannel(i3, i2, green(destination), green(source)), alphaBlendChannel(i3, i2, blue(destination), blue(source)));
    }
    
    private static int alphaBlendChannel(final int resultAlpha, final int sourceAlpha, final int destination, final int source) {
        return (source * sourceAlpha + destination * (resultAlpha - sourceAlpha)) / resultAlpha;
    }
    
    public static int srgbLerp(final float delta, final int color1, final int color2) {
        final int i = Mth.lerpInt(delta, alpha(color1), alpha(color2));
        final int i2 = Mth.lerpInt(delta, red(color1), red(color2));
        final int i3 = Mth.lerpInt(delta, green(color1), green(color2));
        final int i4 = Mth.lerpInt(delta, blue(color1), blue(color2));
        return color(i, i2, i3, i4);
    }
    
    public static int linearLerp(final float delta, final int color1, final int color2) {
        return color(Mth.lerpInt(delta, alpha(color1), alpha(color2)), ARGB.LINEAR_TO_SRGB[Mth.lerpInt(delta, ARGB.SRGB_TO_LINEAR[red(color1)], ARGB.SRGB_TO_LINEAR[red(color2)])] & 0xFF, ARGB.LINEAR_TO_SRGB[Mth.lerpInt(delta, ARGB.SRGB_TO_LINEAR[green(color1)], ARGB.SRGB_TO_LINEAR[green(color2)])] & 0xFF, ARGB.LINEAR_TO_SRGB[Mth.lerpInt(delta, ARGB.SRGB_TO_LINEAR[blue(color1)], ARGB.SRGB_TO_LINEAR[blue(color2)])] & 0xFF);
    }
    
    public static int opaque(final int color) {
        return color | 0xFF000000;
    }
    
    public static int transparent(final int color) {
        return color & 0xFFFFFF;
    }
    
    public static int color(final int alpha, final int color) {
        return alpha << 24 | (color & 0xFFFFFF);
    }
    
    public static int color(final float alpha, final int color) {
        return as8BitChannel(alpha) << 24 | (color & 0xFFFFFF);
    }
    
    public static int white(final float alpha) {
        return as8BitChannel(alpha) << 24 | 0xFFFFFF;
    }
    
    public static int white(final int alpha) {
        return alpha << 24 | 0xFFFFFF;
    }
    
    public static int black(final float alpha) {
        return as8BitChannel(alpha) << 24;
    }
    
    public static int black(final int alpha) {
        return alpha << 24;
    }
    
    public static int colorFromFloat(final float alpha, final float red, final float green, final float blue) {
        return color(as8BitChannel(alpha), as8BitChannel(red), as8BitChannel(green), as8BitChannel(blue));
    }
    
    public static Vector3f vector3fFromRGB24(final int color) {
        return new Vector3f(redFloat(color), greenFloat(color), blueFloat(color));
    }
    
    public static Vector4f vector4fFromARGB32(final int color) {
        return new Vector4f(redFloat(color), greenFloat(color), blueFloat(color), alphaFloat(color));
    }
    
    public static int average(final int color1, final int color2) {
        return color((alpha(color1) + alpha(color2)) / 2, (red(color1) + red(color2)) / 2, (green(color1) + green(color2)) / 2, (blue(color1) + blue(color2)) / 2);
    }
    
    public static int as8BitChannel(final float value) {
        return Mth.floor(value * 255.0f);
    }
    
    public static float alphaFloat(final int color) {
        return from8BitChannel(alpha(color));
    }
    
    public static float redFloat(final int color) {
        return from8BitChannel(red(color));
    }
    
    public static float greenFloat(final int color) {
        return from8BitChannel(green(color));
    }
    
    public static float blueFloat(final int color) {
        return from8BitChannel(blue(color));
    }
    
    private static float from8BitChannel(final int value) {
        return value / 255.0f;
    }
    
    public static int toABGR(final int color) {
        return (color & 0xFF00FF00) | (color & 0xFF0000) >> 16 | (color & 0xFF) << 16;
    }
    
    public static int fromABGR(final int color) {
        return toABGR(color);
    }
    
    public static int setBrightness(final int color, final float brightness) {
        int i = red(color);
        int i2 = green(color);
        int i3 = blue(color);
        final int i4 = alpha(color);
        final int max = Math.max(Math.max(i, i2), i3);
        final int min = Math.min(Math.min(i, i2), i3);
        final float f = (float)(max - min);
        float f2;
        if (max != 0) {
            f2 = f / max;
        }
        else {
            f2 = 0.0f;
        }
        float f3;
        if (f2 == 0.0f) {
            f3 = 0.0f;
        }
        else {
            final float f4 = (max - i) / f;
            final float f5 = (max - i2) / f;
            final float f6 = (max - i3) / f;
            if (i == max) {
                f3 = f6 - f5;
            }
            else if (i2 == max) {
                f3 = 2.0f + f4 - f6;
            }
            else {
                f3 = 4.0f + f5 - f4;
            }
            f3 /= 6.0f;
            if (f3 < 0.0f) {
                ++f3;
            }
        }
        if (f2 == 0.0f) {
            i2 = (i = (i3 = Math.round(brightness * 255.0f)));
            return color(i4, i, i2, i3);
        }
        final float f3x = (f3 - (float)Math.floor(f3)) * 6.0f;
        final float f4x = f3x - (float)Math.floor(f3x);
        final float f5x = brightness * (1.0f - f2);
        final float f7 = brightness * (1.0f - f2 * f4x);
        final float f8 = brightness * (1.0f - f2 * (1.0f - f4x));
        switch ((int)f3x) {
            case 0: {
                i = Math.round(brightness * 255.0f);
                i2 = Math.round(f8 * 255.0f);
                i3 = Math.round(f5x * 255.0f);
                break;
            }
            case 1: {
                i = Math.round(f7 * 255.0f);
                i2 = Math.round(brightness * 255.0f);
                i3 = Math.round(f5x * 255.0f);
                break;
            }
            case 2: {
                i = Math.round(f5x * 255.0f);
                i2 = Math.round(brightness * 255.0f);
                i3 = Math.round(f8 * 255.0f);
                break;
            }
            case 3: {
                i = Math.round(f5x * 255.0f);
                i2 = Math.round(f7 * 255.0f);
                i3 = Math.round(brightness * 255.0f);
                break;
            }
            case 4: {
                i = Math.round(f8 * 255.0f);
                i2 = Math.round(f5x * 255.0f);
                i3 = Math.round(brightness * 255.0f);
                break;
            }
            case 5: {
                i = Math.round(brightness * 255.0f);
                i2 = Math.round(f5x * 255.0f);
                i3 = Math.round(f7 * 255.0f);
                break;
            }
        }
        return color(i4, i, i2, i3);
    }
    
    static {
        SRGB_TO_LINEAR = Util.make(new short[256], shorts -> {
            for (int i = 0; i < shorts.length; ++i) {
                final float f = i / 255.0f;
                shorts[i] = (short)Math.round(computeSrgbToLinear(f) * 1023.0f);
            }
            return;
        });
        LINEAR_TO_SRGB = Util.make(new byte[1024], bytes -> {
            for (int j = 0; j < bytes.length; ++j) {
                final float f2 = j / 1023.0f;
                bytes[j] = (byte)Math.round(computeLinearToSrgb(f2) * 255.0f);
            }
        });
    }
}
