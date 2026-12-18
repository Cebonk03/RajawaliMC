/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import org.bukkit.Difficulty;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CraftDifficulty {
    private static transient /* synthetic */ String lXvLuqzNwZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Difficulty toBukkit(net.minecraft.world.Difficulty difficulty) {
        return switch (difficulty) {
            default -> throw new MatchException(null, null);
            case net.minecraft.world.Difficulty.EASY -> Difficulty.EASY;
            case net.minecraft.world.Difficulty.HARD -> Difficulty.HARD;
            case net.minecraft.world.Difficulty.NORMAL -> Difficulty.NORMAL;
            case net.minecraft.world.Difficulty.PEACEFUL -> Difficulty.PEACEFUL;
        };
    }

    public static net.minecraft.world.Difficulty toMinecraft(Difficulty difficulty) {
        return switch (difficulty) {
            default -> throw new MatchException(null, null);
            case Difficulty.EASY -> net.minecraft.world.Difficulty.EASY;
            case Difficulty.HARD -> net.minecraft.world.Difficulty.HARD;
            case Difficulty.NORMAL -> net.minecraft.world.Difficulty.NORMAL;
            case Difficulty.PEACEFUL -> net.minecraft.world.Difficulty.PEACEFUL;
        };
    }
}

