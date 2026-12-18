/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import com.google.common.base.Preconditions;
import net.minecraft.world.level.Explosion;
import org.bukkit.ExplosionResult;

public final class CraftExplosionResult {
    private static transient /* synthetic */ String BjlwyOuHHL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftExplosionResult() {
    }

    public static ExplosionResult toExplosionResult(Explosion.BlockInteraction effect) {
        Preconditions.checkArgument(effect != null, "explosion effect cannot be null");
        return switch (effect) {
            default -> throw new MatchException(null, null);
            case Explosion.BlockInteraction.KEEP -> ExplosionResult.KEEP;
            case Explosion.BlockInteraction.DESTROY -> ExplosionResult.DESTROY;
            case Explosion.BlockInteraction.DESTROY_WITH_DECAY -> ExplosionResult.DESTROY_WITH_DECAY;
            case Explosion.BlockInteraction.TRIGGER_BLOCK -> ExplosionResult.TRIGGER_BLOCK;
        };
    }
}

