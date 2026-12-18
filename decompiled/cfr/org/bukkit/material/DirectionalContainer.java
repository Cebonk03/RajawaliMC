/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Directional;
import org.bukkit.material.MaterialData;

@Deprecated(since="1.13", forRemoval=true)
public class DirectionalContainer
extends MaterialData
implements Directional {
    private static transient /* synthetic */ String RSnsFJJJmf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DirectionalContainer(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public DirectionalContainer(Material type, byte data) {
        super(type, data);
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        this.setData(switch (face) {
            case BlockFace.NORTH -> 2;
            case BlockFace.SOUTH -> 3;
            case BlockFace.WEST -> 4;
            default -> 5;
        });
    }

    @Override
    public BlockFace getFacing() {
        byte data = this.getData();
        switch (data) {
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
    public String toString() {
        return super.toString() + " facing " + String.valueOf((Object)this.getFacing());
    }

    @Override
    public DirectionalContainer clone() {
        return (DirectionalContainer)super.clone();
    }
}

