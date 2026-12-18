// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.world.Difficulty;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CraftDifficulty
{
    public static org.bukkit.Difficulty toBukkit(final Difficulty difficulty) {
        return switch (difficulty) {
            default -> throw new MatchException(null, null);
            case EASY -> org.bukkit.Difficulty.EASY;
            case HARD -> org.bukkit.Difficulty.HARD;
            case NORMAL -> org.bukkit.Difficulty.NORMAL;
            case PEACEFUL -> org.bukkit.Difficulty.PEACEFUL;
        };
    }
    
    public static Difficulty toMinecraft(final org.bukkit.Difficulty difficulty) {
        return switch (difficulty) {
            default -> throw new MatchException(null, null);
            case EASY -> Difficulty.EASY;
            case HARD -> Difficulty.HARD;
            case NORMAL -> Difficulty.NORMAL;
            case PEACEFUL -> Difficulty.PEACEFUL;
        };
    }
}
