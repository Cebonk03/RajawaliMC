// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import com.google.common.base.Preconditions;
import org.bukkit.ExplosionResult;
import net.minecraft.world.level.Explosion;

public final class CraftExplosionResult
{
    private CraftExplosionResult() {
    }
    
    public static ExplosionResult toExplosionResult(final Explosion.BlockInteraction effect) {
        Preconditions.checkArgument(effect != null, (Object)"explosion effect cannot be null");
        return switch (effect) {
            default -> throw new MatchException(null, null);
            case KEEP -> ExplosionResult.KEEP;
            case DESTROY -> ExplosionResult.DESTROY;
            case DESTROY_WITH_DECAY -> ExplosionResult.DESTROY_WITH_DECAY;
            case TRIGGER_BLOCK -> ExplosionResult.TRIGGER_BLOCK;
        };
    }
}
