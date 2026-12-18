/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Attachable;
import org.bukkit.material.Directional;
import org.bukkit.material.MaterialData;

@Deprecated(since="1.13", forRemoval=true)
public class CocoaPlant
extends MaterialData
implements Directional,
Attachable {
    private static transient /* synthetic */ String UCjbMszdod = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CocoaPlant() {
        super(Material.LEGACY_COCOA);
    }

    @Deprecated(since="1.6.2")
    public CocoaPlant(Material type, byte data) {
        super(type, data);
    }

    public CocoaPlant(CocoaPlantSize sz) {
        this();
        this.setSize(sz);
    }

    public CocoaPlant(CocoaPlantSize sz, BlockFace dir) {
        this();
        this.setSize(sz);
        this.setFacingDirection(dir);
    }

    public CocoaPlantSize getSize() {
        switch (this.getData() & 0xC) {
            case 0: {
                return CocoaPlantSize.SMALL;
            }
            case 4: {
                return CocoaPlantSize.MEDIUM;
            }
        }
        return CocoaPlantSize.LARGE;
    }

    public void setSize(CocoaPlantSize sz) {
        int dat = this.getData() & 3;
        switch (sz.ordinal()) {
            case 0: {
                break;
            }
            case 1: {
                dat |= 4;
                break;
            }
            case 2: {
                dat |= 8;
            }
        }
        this.setData((byte)dat);
    }

    @Override
    public BlockFace getAttachedFace() {
        return this.getFacing().getOppositeFace();
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        int dat = this.getData() & 0xC;
        switch (face) {
            default: {
                break;
            }
            case WEST: {
                dat |= 1;
                break;
            }
            case NORTH: {
                dat |= 2;
                break;
            }
            case EAST: {
                dat |= 3;
            }
        }
        this.setData((byte)dat);
    }

    @Override
    public BlockFace getFacing() {
        switch (this.getData() & 3) {
            case 0: {
                return BlockFace.SOUTH;
            }
            case 1: {
                return BlockFace.WEST;
            }
            case 2: {
                return BlockFace.NORTH;
            }
            case 3: {
                return BlockFace.EAST;
            }
        }
        return null;
    }

    @Override
    public CocoaPlant clone() {
        return (CocoaPlant)super.clone();
    }

    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf((Object)this.getFacing()) + " " + String.valueOf((Object)this.getSize());
    }

    public static enum CocoaPlantSize {
        SMALL,
        MEDIUM,
        LARGE;

    }
}

