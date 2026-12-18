/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.TreeSpecies;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Wood;

@Deprecated(since="1.13", forRemoval=true)
public class Tree
extends Wood {
    protected static final Material DEFAULT_TYPE = Material.LEGACY_LOG;
    protected static final BlockFace DEFAULT_DIRECTION = BlockFace.UP;
    private static transient /* synthetic */ String LuIabuKGMs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Tree() {
        this(DEFAULT_TYPE, DEFAULT_SPECIES, DEFAULT_DIRECTION);
    }

    public Tree(TreeSpecies species) {
        this(DEFAULT_TYPE, species, DEFAULT_DIRECTION);
    }

    public Tree(TreeSpecies species, BlockFace dir) {
        this(DEFAULT_TYPE, species, dir);
    }

    public Tree(Material type) {
        this(type, DEFAULT_SPECIES, DEFAULT_DIRECTION);
    }

    public Tree(Material type, TreeSpecies species) {
        this(type, species, DEFAULT_DIRECTION);
    }

    public Tree(Material type, TreeSpecies species, BlockFace dir) {
        super(type, species);
        this.setDirection(dir);
    }

    @Deprecated(since="1.6.2")
    public Tree(Material type, byte data) {
        super(type, data);
    }

    public BlockFace getDirection() {
        switch (this.getData() >> 2 & 3) {
            default: {
                return BlockFace.UP;
            }
            case 1: {
                return BlockFace.WEST;
            }
            case 2: {
                return BlockFace.NORTH;
            }
            case 3: 
        }
        return BlockFace.SELF;
    }

    public void setDirection(BlockFace dir) {
        this.setData((byte)(this.getData() & 3 | (switch (dir) {
            default -> 0;
            case BlockFace.WEST, BlockFace.EAST -> 4;
            case BlockFace.NORTH, BlockFace.SOUTH -> 8;
            case BlockFace.SELF -> 12;
        })));
    }

    @Override
    public String toString() {
        return String.valueOf((Object)this.getSpecies()) + " " + String.valueOf((Object)this.getDirection()) + " " + super.toString();
    }

    @Override
    public Tree clone() {
        return (Tree)super.clone();
    }
}

