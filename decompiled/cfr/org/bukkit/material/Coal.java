/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.CoalType;
import org.bukkit.Material;
import org.bukkit.material.MaterialData;

@Deprecated(since="1.13", forRemoval=true)
public class Coal
extends MaterialData {
    private static transient /* synthetic */ String lDEGhIaHOG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Coal() {
        super(Material.LEGACY_COAL);
    }

    public Coal(CoalType type) {
        this();
        this.setType(type);
    }

    public Coal(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public Coal(Material type, byte data) {
        super(type, data);
    }

    public CoalType getType() {
        return CoalType.getByData(this.getData());
    }

    public void setType(CoalType type) {
        this.setData(type.getData());
    }

    @Override
    public String toString() {
        return String.valueOf((Object)this.getType()) + " " + super.toString();
    }

    @Override
    public Coal clone() {
        return (Coal)super.clone();
    }
}

