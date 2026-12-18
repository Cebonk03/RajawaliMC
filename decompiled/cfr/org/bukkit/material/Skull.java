/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Directional;
import org.bukkit.material.MaterialData;

@Deprecated(since="1.13", forRemoval=true)
public class Skull
extends MaterialData
implements Directional {
    private static transient /* synthetic */ String amDmgNmAJk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Skull() {
        super(Material.LEGACY_SKULL);
    }

    public Skull(BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }

    public Skull(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public Skull(Material type, byte data) {
        super(type, data);
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        this.setData((byte)(switch (face) {
            default -> 1;
            case BlockFace.NORTH -> 2;
            case BlockFace.WEST -> 4;
            case BlockFace.SOUTH -> 3;
            case BlockFace.EAST -> 5;
        }));
    }

    @Override
    public BlockFace getFacing() {
        byte data = this.getData();
        switch (data) {
            default: {
                return BlockFace.SELF;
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
            case 5: 
        }
        return BlockFace.EAST;
    }

    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf((Object)this.getFacing());
    }

    @Override
    public Skull clone() {
        return (Skull)super.clone();
    }
}

