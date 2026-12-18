/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;
import org.bukkit.block.data.FaceAttachable;
import org.bukkit.block.data.Powerable;
import org.jetbrains.annotations.NotNull;

public interface Switch
extends Directional,
FaceAttachable,
Powerable {
    @Override
    @NotNull
    public FaceAttachable.AttachedFace getAttachedFace();

    @Override
    public void setAttachedFace(@NotNull FaceAttachable.AttachedFace var1);

    @Deprecated(since="1.15.2")
    @NotNull
    default public Face getFace() {
        return Face.valueOf(this.getAttachedFace().name());
    }

    @Deprecated(since="1.15.2")
    default public void setFace(@NotNull Face face) {
        this.setAttachedFace(FaceAttachable.AttachedFace.valueOf(face.name()));
    }

    @Deprecated(since="1.15.2")
    public static enum Face {
        FLOOR,
        WALL,
        CEILING;

    }
}

