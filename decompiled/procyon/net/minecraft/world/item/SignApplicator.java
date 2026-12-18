// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.Level;

public interface SignApplicator
{
    boolean tryApplyToSign(final Level p0, final SignBlockEntity p1, final boolean p2, final Player p3);
    
    default boolean canApplyToSign(final SignText text, final Player player) {
        return text.hasMessage(player);
    }
}
