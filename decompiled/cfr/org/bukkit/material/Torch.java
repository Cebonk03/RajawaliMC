/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.SimpleAttachableMaterialData;

@Deprecated(since="1.13", forRemoval=true)
public class Torch
extends SimpleAttachableMaterialData {
    private static transient /* synthetic */ String VVuuFReOzk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Torch() {
        super(Material.LEGACY_TORCH);
    }

    public Torch(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public Torch(Material type, byte data) {
        super(type, data);
    }

    @Override
    public BlockFace getAttachedFace() {
        byte data = this.getData();
        switch (data) {
            case 1: {
                return BlockFace.WEST;
            }
            case 2: {
                return BlockFace.EAST;
            }
            case 3: {
                return BlockFace.NORTH;
            }
            case 4: {
                return BlockFace.SOUTH;
            }
        }
        return BlockFace.DOWN;
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        this.setData(switch (face) {
            case BlockFace.EAST -> 1;
            case BlockFace.WEST -> 2;
            case BlockFace.SOUTH -> 3;
            case BlockFace.NORTH -> 4;
            default -> 5;
        });
    }

    @Override
    public Torch clone() {
        return (Torch)super.clone();
    }
}

