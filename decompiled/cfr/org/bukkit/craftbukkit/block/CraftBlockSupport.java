/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.SupportType;
import org.bukkit.block.BlockSupport;

public final class CraftBlockSupport {
    private static transient /* synthetic */ String qIuOxKQPPK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftBlockSupport() {
    }

    public static BlockSupport toBukkit(SupportType support) {
        return switch (support) {
            case SupportType.FULL -> BlockSupport.FULL;
            case SupportType.CENTER -> BlockSupport.CENTER;
            case SupportType.RIGID -> BlockSupport.RIGID;
            default -> throw new IllegalArgumentException("Unsupported EnumBlockSupport type: " + String.valueOf((Object)support) + ". This is a bug.");
        };
    }

    public static SupportType toNMS(BlockSupport support) {
        return switch (support) {
            case BlockSupport.FULL -> SupportType.FULL;
            case BlockSupport.CENTER -> SupportType.CENTER;
            case BlockSupport.RIGID -> SupportType.RIGID;
            default -> throw new IllegalArgumentException("Unsupported BlockSupport type: " + String.valueOf((Object)support) + ". This is a bug.");
        };
    }
}

