/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper;

import io.papermc.paper.InternalAPIBridge;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface SkinParts {
    @Contract(value="-> new", pure=true)
    public static Mutable allParts() {
        return InternalAPIBridge.get().allSkinParts();
    }

    public boolean hasCapeEnabled();

    public boolean hasJacketEnabled();

    public boolean hasLeftSleeveEnabled();

    public boolean hasRightSleeveEnabled();

    public boolean hasLeftPantsEnabled();

    public boolean hasRightPantsEnabled();

    public boolean hasHatsEnabled();

    public int getRaw();

    public Mutable mutableCopy();

    public static interface Mutable
    extends SkinParts {
        public void setCapeEnabled(boolean var1);

        public void setJacketEnabled(boolean var1);

        public void setLeftSleeveEnabled(boolean var1);

        public void setRightSleeveEnabled(boolean var1);

        public void setLeftPantsEnabled(boolean var1);

        public void setRightPantsEnabled(boolean var1);

        public void setHatsEnabled(boolean var1);

        public SkinParts immutableCopy();
    }
}

