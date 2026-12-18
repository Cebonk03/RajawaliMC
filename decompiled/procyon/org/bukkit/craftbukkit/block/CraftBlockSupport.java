// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockSupport;
import net.minecraft.world.level.block.SupportType;

public final class CraftBlockSupport
{
    private CraftBlockSupport() {
    }
    
    public static BlockSupport toBukkit(final SupportType support) {
        return switch (support) {
            case FULL -> BlockSupport.FULL;
            case CENTER -> BlockSupport.CENTER;
            case RIGID -> BlockSupport.RIGID;
            default -> throw new IllegalArgumentException("Unsupported EnumBlockSupport type: " + String.valueOf(support) + ". This is a bug.");
        };
    }
    
    public static SupportType toNMS(final BlockSupport support) {
        return switch (support) {
            case FULL -> SupportType.FULL;
            case CENTER -> SupportType.CENTER;
            case RIGID -> SupportType.RIGID;
            default -> throw new IllegalArgumentException("Unsupported BlockSupport type: " + String.valueOf(support) + ". This is a bug.");
        };
    }
}
