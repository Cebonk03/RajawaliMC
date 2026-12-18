/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.math;

import io.papermc.paper.math.RotationImpl;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Rotation {
    public static Rotation rotation(float yaw, float pitch) {
        return new RotationImpl(yaw, pitch);
    }

    public float pitch();

    public float yaw();
}

