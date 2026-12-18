/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Directional;
import org.bukkit.material.MaterialData;

@Deprecated(since="1.13", forRemoval=true)
public class Stairs
extends MaterialData
implements Directional {
    private static transient /* synthetic */ String vPfKkhEVFp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Stairs(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public Stairs(Material type, byte data) {
        super(type, data);
    }

    public BlockFace getAscendingDirection() {
        byte data = this.getData();
        switch (data & 3) {
            default: {
                return BlockFace.EAST;
            }
            case 1: {
                return BlockFace.WEST;
            }
            case 2: {
                return BlockFace.SOUTH;
            }
            case 3: 
        }
        return BlockFace.NORTH;
    }

    public BlockFace getDescendingDirection() {
        return this.getAscendingDirection().getOppositeFace();
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        this.setData((byte)(this.getData() & 0xC | (switch (face) {
            case BlockFace.NORTH -> 3;
            case BlockFace.SOUTH -> 2;
            default -> 0;
            case BlockFace.WEST -> 1;
        })));
    }

    @Override
    public BlockFace getFacing() {
        return this.getDescendingDirection();
    }

    public boolean isInverted() {
        return (this.getData() & 4) != 0;
    }

    public void setInverted(boolean inv) {
        int dat = this.getData() & 3;
        if (inv) {
            dat |= 4;
        }
        this.setData((byte)dat);
    }

    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf((Object)this.getFacing()) + (this.isInverted() ? " inverted" : "");
    }

    @Override
    public Stairs clone() {
        return (Stairs)super.clone();
    }
}

