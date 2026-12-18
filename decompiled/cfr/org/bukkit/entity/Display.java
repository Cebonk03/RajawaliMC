/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.google.common.base.Preconditions;
import org.bukkit.Color;
import org.bukkit.entity.Entity;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public interface Display
extends Entity {
    @NotNull
    public Transformation getTransformation();

    public void setTransformation(@NotNull Transformation var1);

    public void setTransformationMatrix(@NotNull Matrix4f var1);

    public int getInterpolationDuration();

    public void setInterpolationDuration(int var1);

    public int getTeleportDuration();

    public void setTeleportDuration(int var1);

    public float getViewRange();

    public void setViewRange(float var1);

    public float getShadowRadius();

    public void setShadowRadius(float var1);

    public float getShadowStrength();

    public void setShadowStrength(float var1);

    public float getDisplayWidth();

    public void setDisplayWidth(float var1);

    public float getDisplayHeight();

    public void setDisplayHeight(float var1);

    public int getInterpolationDelay();

    public void setInterpolationDelay(int var1);

    @NotNull
    public Billboard getBillboard();

    public void setBillboard(@NotNull Billboard var1);

    @Nullable
    public Color getGlowColorOverride();

    public void setGlowColorOverride(@Nullable Color var1);

    @Nullable
    public Brightness getBrightness();

    public void setBrightness(@Nullable Brightness var1);

    public static class Brightness {
        private final int blockLight;
        private final int skyLight;
        private static transient /* synthetic */ String fSmYPWtUok = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Brightness(int blockLight, int skyLight) {
            Preconditions.checkArgument(0 <= blockLight && blockLight <= 15, "Block brightness out of range: %s", blockLight);
            Preconditions.checkArgument(0 <= skyLight && skyLight <= 15, "Sky brightness out of range: %s", skyLight);
            this.blockLight = blockLight;
            this.skyLight = skyLight;
        }

        public int getBlockLight() {
            return this.blockLight;
        }

        public int getSkyLight() {
            return this.skyLight;
        }

        public int hashCode() {
            int hash = 7;
            hash = 47 * hash + this.blockLight;
            hash = 47 * hash + this.skyLight;
            return hash;
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (this.getClass() != obj.getClass()) {
                return false;
            }
            Brightness other = (Brightness)obj;
            if (this.blockLight != other.blockLight) {
                return false;
            }
            return this.skyLight == other.skyLight;
        }

        public String toString() {
            return "Brightness{blockLight=" + this.blockLight + ", skyLight=" + this.skyLight + "}";
        }
    }

    public static enum Billboard {
        FIXED,
        VERTICAL,
        HORIZONTAL,
        CENTER;

    }
}

