// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.format;

import org.jetbrains.annotations.Nullable;
import org.intellij.lang.annotations.Pattern;
import net.kyori.adventure.util.RGBLike;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.util.ARGBLike;

public interface ShadowColor extends StyleBuilderApplicable, ARGBLike
{
    @NotNull
    default ShadowColor lerp(final float t, @NotNull final ARGBLike a, @NotNull final ARGBLike b) {
        final float clampedT = Math.min(1.0f, Math.max(0.0f, t));
        final int ar = a.red();
        final int br = b.red();
        final int ag = a.green();
        final int bg = b.green();
        final int ab = a.blue();
        final int bb = b.blue();
        final int aa = a.alpha();
        final int ba = b.alpha();
        return shadowColor(Math.round(ar + clampedT * (br - ar)), Math.round(ag + clampedT * (bg - ag)), Math.round(ab + clampedT * (bb - ab)), Math.round(aa + clampedT * (ba - aa)));
    }
    
    @NotNull
    default ShadowColor none() {
        return ShadowColorImpl.NONE;
    }
    
    @Contract(pure = true)
    @NotNull
    default ShadowColor shadowColor(final int argb) {
        if (argb == 0) {
            return none();
        }
        return new ShadowColorImpl(argb);
    }
    
    @Contract(pure = true)
    @NotNull
    default ShadowColor shadowColor(final int red, final int green, final int blue, final int alpha) {
        final int value = (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
        if (value == 0) {
            return none();
        }
        return new ShadowColorImpl(value);
    }
    
    @Contract(pure = true)
    @NotNull
    default ShadowColor shadowColor(@NotNull final RGBLike rgb, final int alpha) {
        return shadowColor(rgb.red(), rgb.green(), rgb.blue(), alpha);
    }
    
    @NotNull
    default ShadowColor shadowColor(@NotNull final ARGBLike argb) {
        if (argb instanceof ShadowColor) {
            return (ShadowColor)argb;
        }
        return shadowColor(argb.red(), argb.green(), argb.blue(), argb.alpha());
    }
    
    @Contract(pure = true)
    @Nullable
    default ShadowColor fromHexString(@Pattern("#[0-9a-fA-F]{8}") @NotNull final String hex) {
        if (hex.length() != 9) {
            return null;
        }
        if (!hex.startsWith("#")) {
            return null;
        }
        try {
            final int r = Integer.parseInt(hex.substring(1, 3), 16);
            final int g = Integer.parseInt(hex.substring(3, 5), 16);
            final int b = Integer.parseInt(hex.substring(5, 7), 16);
            final int a = Integer.parseInt(hex.substring(7, 9), 16);
            return new ShadowColorImpl(a << 24 | r << 16 | g << 8 | b);
        }
        catch (final NumberFormatException ignored) {
            return null;
        }
    }
    
    @NotNull
    default String asHexString() {
        final int argb = this.value();
        final int a = argb >> 24 & 0xFF;
        final int r = argb >> 16 & 0xFF;
        final int g = argb >> 8 & 0xFF;
        final int b = argb & 0xFF;
        return String.format("#%02X%02X%02X%02X", r, g, b, a);
    }
    
    default int red() {
        return this.value() >> 16 & 0xFF;
    }
    
    default int green() {
        return this.value() >> 8 & 0xFF;
    }
    
    default int blue() {
        return this.value() & 0xFF;
    }
    
    default int alpha() {
        return this.value() >> 24 & 0xFF;
    }
    
    int value();
    
    default void styleApply(final Style.Builder style) {
        style.shadowColor(this);
    }
}
