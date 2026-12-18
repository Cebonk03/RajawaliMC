/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data;

import org.bukkit.block.data.BlockData;

public interface Segmentable
extends BlockData {
    public int getSegmentAmount();

    public void setSegmentAmount(int var1);

    public int getMinimumSegmentAmount();

    public int getMaximumSegmentAmount();
}

