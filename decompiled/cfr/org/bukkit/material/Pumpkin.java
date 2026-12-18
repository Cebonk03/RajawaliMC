/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Directional;
import org.bukkit.material.MaterialData;

@Deprecated(since="1.13", forRemoval=true)
public class Pumpkin
extends MaterialData
implements Directional {
    private static transient /* synthetic */ String fsIkueVvbt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Pumpkin() {
        super(Material.LEGACY_PUMPKIN);
    }

    public Pumpkin(BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }

    public Pumpkin(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public Pumpkin(Material type, byte data) {
        super(type, data);
    }

    public boolean isLit() {
        return this.getItemType() == Material.LEGACY_JACK_O_LANTERN;
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        this.setData(switch (face) {
            case BlockFace.NORTH -> 0;
            case BlockFace.EAST -> 1;
            case BlockFace.SOUTH -> 2;
            default -> 3;
        });
    }

    @Override
    public BlockFace getFacing() {
        byte data = this.getData();
        switch (data) {
            case 0: {
                return BlockFace.NORTH;
            }
            case 1: {
                return BlockFace.EAST;
            }
            case 2: {
                return BlockFace.SOUTH;
            }
        }
        return BlockFace.EAST;
    }

    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf((Object)this.getFacing()) + " " + (this.isLit() ? "" : "NOT ") + "LIT";
    }

    @Override
    public Pumpkin clone() {
        return (Pumpkin)super.clone();
    }
}

