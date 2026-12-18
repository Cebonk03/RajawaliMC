/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jetbrains.annotations.NotNull;

public interface ColorableArmorMeta
extends ArmorMeta,
LeatherArmorMeta {
    @Override
    @NotNull
    public ColorableArmorMeta clone();
}

