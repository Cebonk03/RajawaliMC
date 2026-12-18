/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity.minecart;

import org.bukkit.entity.Minecart;

public interface PoweredMinecart
extends Minecart {
    public int getFuel();

    public void setFuel(int var1);

    public double getPushX();

    public double getPushZ();

    public void setPushX(double var1);

    public void setPushZ(double var1);
}

