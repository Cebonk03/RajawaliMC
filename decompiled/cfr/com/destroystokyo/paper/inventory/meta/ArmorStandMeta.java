/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.inventory.meta;

import org.bukkit.inventory.meta.ItemMeta;

public interface ArmorStandMeta
extends ItemMeta {
    public boolean isInvisible();

    public boolean hasNoBasePlate();

    public boolean shouldShowArms();

    public boolean isSmall();

    public boolean isMarker();

    public void setInvisible(boolean var1);

    public void setNoBasePlate(boolean var1);

    public void setShowArms(boolean var1);

    public void setSmall(boolean var1);

    public void setMarker(boolean var1);
}

