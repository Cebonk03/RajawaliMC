// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(forRemoval = true, since = "1.13")
public class Banner extends MaterialData implements Attachable
{
    public Banner() {
        super(Material.LEGACY_BANNER);
    }
    
    public Banner(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.8")
    public Banner(final Material type, final byte data) {
        super(type, data);
    }
    
    public boolean isWallBanner() {
        return this.getItemType() == Material.LEGACY_WALL_BANNER;
    }
    
    @Override
    public BlockFace getAttachedFace() {
        if (!this.isWallBanner()) {
            return BlockFace.DOWN;
        }
        final byte data = this.getData();
        switch (data) {
            case 2: {
                return BlockFace.SOUTH;
            }
            case 3: {
                return BlockFace.NORTH;
            }
            case 4: {
                return BlockFace.EAST;
            }
            case 5: {
                return BlockFace.WEST;
            }
            default: {
                return null;
            }
        }
    }
    
    @Override
    public BlockFace getFacing() {
        final byte data = this.getData();
        if (this.isWallBanner()) {
            return this.getAttachedFace().getOppositeFace();
        }
        switch (data) {
            case 0: {
                return BlockFace.SOUTH;
            }
            case 1: {
                return BlockFace.SOUTH_SOUTH_WEST;
            }
            case 2: {
                return BlockFace.SOUTH_WEST;
            }
            case 3: {
                return BlockFace.WEST_SOUTH_WEST;
            }
            case 4: {
                return BlockFace.WEST;
            }
            case 5: {
                return BlockFace.WEST_NORTH_WEST;
            }
            case 6: {
                return BlockFace.NORTH_WEST;
            }
            case 7: {
                return BlockFace.NORTH_NORTH_WEST;
            }
            case 8: {
                return BlockFace.NORTH;
            }
            case 9: {
                return BlockFace.NORTH_NORTH_EAST;
            }
            case 10: {
                return BlockFace.NORTH_EAST;
            }
            case 11: {
                return BlockFace.EAST_NORTH_EAST;
            }
            case 12: {
                return BlockFace.EAST;
            }
            case 13: {
                return BlockFace.EAST_SOUTH_EAST;
            }
            case 14: {
                return BlockFace.SOUTH_EAST;
            }
            case 15: {
                return BlockFace.SOUTH_SOUTH_EAST;
            }
            default: {
                return null;
            }
        }
    }
    
    @Override
    public void setFacingDirection(final BlockFace face) {
        byte data = 0;
        if (this.isWallBanner()) {
            switch (face) {
                case NORTH: {
                    data = 2;
                    break;
                }
                case SOUTH: {
                    data = 3;
                    break;
                }
                case WEST: {
                    data = 4;
                    break;
                }
                default: {
                    data = 5;
                    break;
                }
            }
        }
        else {
            switch (face) {
                case SOUTH: {
                    data = 0;
                    break;
                }
                case SOUTH_SOUTH_WEST: {
                    data = 1;
                    break;
                }
                case SOUTH_WEST: {
                    data = 2;
                    break;
                }
                case WEST_SOUTH_WEST: {
                    data = 3;
                    break;
                }
                case WEST: {
                    data = 4;
                    break;
                }
                case WEST_NORTH_WEST: {
                    data = 5;
                    break;
                }
                case NORTH_WEST: {
                    data = 6;
                    break;
                }
                case NORTH_NORTH_WEST: {
                    data = 7;
                    break;
                }
                case NORTH: {
                    data = 8;
                    break;
                }
                case NORTH_NORTH_EAST: {
                    data = 9;
                    break;
                }
                case NORTH_EAST: {
                    data = 10;
                    break;
                }
                case EAST_NORTH_EAST: {
                    data = 11;
                    break;
                }
                case EAST: {
                    data = 12;
                    break;
                }
                case EAST_SOUTH_EAST: {
                    data = 13;
                    break;
                }
                case SOUTH_SOUTH_EAST: {
                    data = 15;
                    break;
                }
                default: {
                    data = 14;
                    break;
                }
            }
        }
        this.setData(data);
    }
    
    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf(this.getFacing());
    }
    
    @Override
    public Banner clone() {
        return (Banner)super.clone();
    }
}
