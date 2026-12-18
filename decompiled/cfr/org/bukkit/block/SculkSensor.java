/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import org.bukkit.block.TileState;

public interface SculkSensor
extends TileState {
    public int getLastVibrationFrequency();

    public void setLastVibrationFrequency(int var1);

    public int getListenerRange();

    public void setListenerRange(int var1);
}

