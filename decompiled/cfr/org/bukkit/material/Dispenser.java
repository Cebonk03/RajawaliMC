/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.FurnaceAndDispenser;

@Deprecated(since="1.13", forRemoval=true)
public class Dispenser
extends FurnaceAndDispenser {
    private static transient /* synthetic */ String UbbxvkpTYc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Dispenser() {
        super(Material.LEGACY_DISPENSER);
    }

    public Dispenser(BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }

    public Dispenser(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public Dispenser(Material type, byte data) {
        super(type, data);
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        this.setData(switch (face) {
            case BlockFace.DOWN -> 0;
            case BlockFace.UP -> 1;
            case BlockFace.NORTH -> 2;
            case BlockFace.SOUTH -> 3;
            case BlockFace.WEST -> 4;
            default -> 5;
        });
    }

    @Override
    public BlockFace getFacing() {
        int data = this.getData() & 7;
        switch (data) {
            case 0: {
                return BlockFace.DOWN;
            }
            case 1: {
                return BlockFace.UP;
            }
            case 2: {
                return BlockFace.NORTH;
            }
            case 3: {
                return BlockFace.SOUTH;
            }
            case 4: {
                return BlockFace.WEST;
            }
        }
        return BlockFace.EAST;
    }

    @Override
    public Dispenser clone() {
        return (Dispenser)super.clone();
    }
}

