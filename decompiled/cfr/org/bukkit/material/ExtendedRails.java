/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Rails;

@Deprecated(since="1.13", forRemoval=true)
public class ExtendedRails
extends Rails {
    private static transient /* synthetic */ String TaYseyCoGt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ExtendedRails(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public ExtendedRails(Material type, byte data) {
        super(type, data);
    }

    @Override
    public boolean isCurve() {
        return false;
    }

    @Override
    @Deprecated(since="1.6.2")
    protected byte getConvertedData() {
        return (byte)(this.getData() & 7);
    }

    @Override
    public void setDirection(BlockFace face, boolean isOnSlope) {
        boolean extraBitSet;
        boolean bl = extraBitSet = (this.getData() & 8) == 8;
        if (face != BlockFace.WEST && face != BlockFace.EAST && face != BlockFace.NORTH && face != BlockFace.SOUTH) {
            throw new IllegalArgumentException("Detector rails and powered rails cannot be set on a curve!");
        }
        super.setDirection(face, isOnSlope);
        this.setData((byte)(extraBitSet ? this.getData() | 8 : this.getData() & 0xFFFFFFF7));
    }

    @Override
    public ExtendedRails clone() {
        return (ExtendedRails)super.clone();
    }
}

