// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material.types;

import com.google.common.collect.Maps;
import org.jetbrains.annotations.Nullable;
import org.bukkit.block.BlockFace;
import java.util.Map;

@Deprecated(forRemoval = true)
public enum MushroomBlockTexture
{
    ALL_PORES(0, (BlockFace)null), 
    CAP_NORTH_WEST(1, BlockFace.NORTH_WEST), 
    CAP_NORTH(2, BlockFace.NORTH), 
    CAP_NORTH_EAST(3, BlockFace.NORTH_EAST), 
    CAP_WEST(4, BlockFace.WEST), 
    CAP_TOP(5, BlockFace.UP), 
    CAP_EAST(6, BlockFace.EAST), 
    CAP_SOUTH_WEST(7, BlockFace.SOUTH_WEST), 
    CAP_SOUTH(8, BlockFace.SOUTH), 
    CAP_SOUTH_EAST(9, BlockFace.SOUTH_EAST), 
    STEM_SIDES(10, (BlockFace)null), 
    ALL_CAP(14, BlockFace.SELF), 
    ALL_STEM(15, (BlockFace)null);
    
    private static final Map<Byte, MushroomBlockTexture> BY_DATA;
    private static final Map<BlockFace, MushroomBlockTexture> BY_BLOCKFACE;
    private final Byte data;
    private final BlockFace capFace;
    
    private MushroomBlockTexture(final int data, final BlockFace capFace) {
        this.data = (byte)data;
        this.capFace = capFace;
    }
    
    @Deprecated(since = "1.9", forRemoval = true)
    public byte getData() {
        return this.data;
    }
    
    @Nullable
    public BlockFace getCapFace() {
        return this.capFace;
    }
    
    @Deprecated(since = "1.9", forRemoval = true)
    @Nullable
    public static MushroomBlockTexture getByData(final byte data) {
        return MushroomBlockTexture.BY_DATA.get(data);
    }
    
    @Nullable
    public static MushroomBlockTexture getCapByFace(@Nullable final BlockFace face) {
        return MushroomBlockTexture.BY_BLOCKFACE.get(face);
    }
    
    static {
        BY_DATA = Maps.newHashMap();
        BY_BLOCKFACE = Maps.newHashMap();
        for (final MushroomBlockTexture type : values()) {
            MushroomBlockTexture.BY_DATA.put(type.data, type);
            MushroomBlockTexture.BY_BLOCKFACE.put(type.capFace, type);
        }
    }
}
