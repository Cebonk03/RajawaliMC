/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.DirectionalContainer;

@Deprecated(since="1.13", forRemoval=true)
public class Chest
extends DirectionalContainer {
    private static transient /* synthetic */ String QGGcmmLhFH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Chest() {
        super(Material.LEGACY_CHEST);
    }

    public Chest(BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }

    public Chest(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public Chest(Material type, byte data) {
        super(type, data);
    }

    @Override
    public Chest clone() {
        return (Chest)super.clone();
    }
}

