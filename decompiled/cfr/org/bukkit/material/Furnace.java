/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.FurnaceAndDispenser;

@Deprecated(since="1.13", forRemoval=true)
public class Furnace
extends FurnaceAndDispenser {
    private static transient /* synthetic */ String ShuDIhtGxi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Furnace() {
        super(Material.LEGACY_FURNACE);
    }

    public Furnace(BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }

    public Furnace(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public Furnace(Material type, byte data) {
        super(type, data);
    }

    @Override
    public Furnace clone() {
        return (Furnace)super.clone();
    }
}

