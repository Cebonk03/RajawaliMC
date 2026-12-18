/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gizmos;

import java.util.OptionalDouble;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

public record TextGizmo(Vec3 pos, String text, Style style) implements Gizmo
{
    private static transient /* synthetic */ String CERTwAfCeo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        Style style = alphaMultiplier < 1.0f ? new Style(ARGB.multiplyAlpha(this.style.color, alphaMultiplier), this.style.scale, this.style.adjustLeft) : this.style;
        primitives.addText(this.pos, this.text, style);
    }

    public record Style(int color, float scale, OptionalDouble adjustLeft) {
        public static final float DEFAULT_SCALE = 0.32f;
        private static transient /* synthetic */ String jgkAGroksn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static Style whiteAndCentered() {
            return new Style(-1, 0.32f, OptionalDouble.empty());
        }

        public static Style forColorAndCentered(int color) {
            return new Style(color, 0.32f, OptionalDouble.empty());
        }

        public static Style forColor(int color) {
            return new Style(color, 0.32f, OptionalDouble.of(0.0));
        }

        public Style withScale(float scale) {
            return new Style(this.color, scale, this.adjustLeft);
        }

        public Style withLeftAlignment(float adjustLeft) {
            return new Style(this.color, this.scale, OptionalDouble.of(adjustLeft));
        }
    }
}

